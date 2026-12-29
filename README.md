# Activité Pratique N°3 : Event Driven Architecture

Application de gestion de comptes bancaires avec **CQRS** et **Event Sourcing** (Spring Boot, Java 21, Axon Framework, Axon Server, PostgreSQL).

## Architecture

```
                 COMMANDES                                    LECTURE
 POST /commands/accounts                          GET /query/accounts
        |                                                |
 AccountCommandController                         AccountQueryController
        | CommandGateway                                 | QueryGateway
 AccountAggregate                                 AccountQueryHandler
   @CommandHandler       (décision)                      |
   @EventSourcingHandler (évolution)              PostgreSQL (Account, AccountOperation)
        | événements                                     ^
   Event Store (Axon Server) ---------------> AccountEventHandler
                                                         | QueryUpdateEmitter
                                                  GET .../watch (SSE)
```

- **Côté commande** (`command`) : l'agrégat vérifie les règles métier, puis émet des événements. L'état n'est jamais stocké : il est reconstruit en rejouant les événements.
- **Côté lecture** (`query`) : `AccountEventHandler` projette les événements dans des tables relationnelles.
- **Commun** (`common`) : événements, énumérations, erreurs.

La base de lecture est mise à jour de façon asynchrone : une lecture faite juste après une commande peut renvoyer l'ancien état pendant un court instant.

## Règles métier

- Le solde initial est positif ou nul, et le compte est activé à sa création.
- Un crédit ou un débit exige un compte activé, un montant strictement positif et la devise du compte.
- Un débit exige un solde suffisant.

Une règle non respectée renvoie HTTP 409, un compte inconnu HTTP 404.

## Lancement

Prérequis : Java 21, Maven, Docker.

```bash
docker compose up -d
mvn test
mvn spring-boot:run
```

| Service | Adresse |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Axon Server | http://localhost:8024 |
| PgAdmin | http://localhost:5050 (admin@admin.com / admin) |

Dans PgAdmin, ajouter le serveur `postgres`, port `5432`, utilisateur et mot de passe `accounts`. Depuis la machine hôte, le port est `5433`.

### Sans Axon Server (étapes 1 à 6)

L'Event Store est alors la table `domain_event_entry` de PostgreSQL. Le profil désactive le connecteur, ce qui remplace l'exclusion de `axon-server-connector` dans le `pom.xml` :

```bash
docker compose up -d postgres pgadmin
mvn spring-boot:run -Dspring-boot.run.profiles=local-store
```

Avant de changer de mode, vider les données avec `docker compose down -v` : la position de lecture enregistrée ne correspond qu'à un seul Event Store.

## Scénario de démonstration

```bash
# 1. Créer un compte
ID=$(curl -s -X POST localhost:8080/commands/accounts -H 'Content-Type: application/json' \
  -d '{"initialBalance": 1000, "currency": "MAD"}')

# 2. Suivre les opérations en temps réel (dans un second terminal, avec le même ID)
curl -N localhost:8080/query/accounts/$ID/watch

# 3. Créditer, puis débiter
curl -X POST localhost:8080/commands/accounts/credit -H 'Content-Type: application/json' \
  -d "{\"accountId\": \"$ID\", \"amount\": 500, \"currency\": \"MAD\"}"
curl -X POST localhost:8080/commands/accounts/debit -H 'Content-Type: application/json' \
  -d "{\"accountId\": \"$ID\", \"amount\": 200, \"currency\": \"MAD\"}"

# 4. Relevé (solde attendu : 1300) et contenu de l'Event Store
curl localhost:8080/query/accounts/$ID/statement
curl localhost:8080/commands/accounts/$ID/events

# 5. Suspendre le compte : le crédit suivant doit être refusé (409)
curl -X PUT localhost:8080/commands/accounts/$ID/status -H 'Content-Type: application/json' \
  -d '{"status": "SUSPENDED"}'
curl -i -X POST localhost:8080/commands/accounts/credit -H 'Content-Type: application/json' \
  -d "{\"accountId\": \"$ID\", \"amount\": 10, \"currency\": \"MAD\"}"
```
