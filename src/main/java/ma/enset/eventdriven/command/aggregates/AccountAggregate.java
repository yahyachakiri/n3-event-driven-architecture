package ma.enset.eventdriven.command.aggregates;

import ma.enset.eventdriven.command.commands.AddAccountCommand;
import ma.enset.eventdriven.command.commands.CreditAccountCommand;
import ma.enset.eventdriven.command.commands.DebitAccountCommand;
import ma.enset.eventdriven.command.commands.UpdateAccountStatusCommand;
import ma.enset.eventdriven.common.enums.AccountStatus;
import ma.enset.eventdriven.common.events.AccountActivatedEvent;
import ma.enset.eventdriven.common.events.AccountCreatedEvent;
import ma.enset.eventdriven.common.events.AccountCreditedEvent;
import ma.enset.eventdriven.common.events.AccountDebitedEvent;
import ma.enset.eventdriven.common.events.AccountStatusUpdatedEvent;
import ma.enset.eventdriven.common.exceptions.BusinessRuleException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

/**
 * Les @CommandHandler sont la fonction de décision : ils vérifient les règles et émettent des événements.
 * Les @EventSourcingHandler sont la fonction d'évolution : eux seuls modifient l'état.
 */
@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private BigDecimal balance;
    private String currency;
    private AccountStatus status;

    /** Requis par Axon pour reconstruire l'agrégat à partir de ses événements. */
    protected AccountAggregate() {
    }

    // ---------- Décision ----------

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        if (command.initialBalance().signum() < 0) {
            throw new BusinessRuleException("Le solde initial ne peut pas être négatif");
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.accountId(), command.initialBalance(), command.currency(), AccountStatus.CREATED));
        AggregateLifecycle.apply(new AccountActivatedEvent(command.accountId(), AccountStatus.ACTIVATED));
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        checkOperation(command.amount(), command.currency());
        AggregateLifecycle.apply(new AccountCreditedEvent(accountId, command.amount(), currency));
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        checkOperation(command.amount(), command.currency());
        if (balance.compareTo(command.amount()) < 0) {
            throw new BusinessRuleException("Solde insuffisant : " + balance + " " + currency);
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(accountId, command.amount(), currency));
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        if (command.status() == AccountStatus.CREATED) {
            throw new BusinessRuleException("Un compte ne peut pas revenir au statut CREATED");
        }
        if (command.status() == status) {
            throw new BusinessRuleException("Le compte a déjà le statut " + status);
        }
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(accountId, status, command.status()));
    }

    private void checkOperation(BigDecimal amount, String operationCurrency) {
        if (status != AccountStatus.ACTIVATED) {
            throw new BusinessRuleException("Le compte n'est pas activé (statut : " + status + ")");
        }
        if (amount.signum() <= 0) {
            throw new BusinessRuleException("Le montant doit être strictement positif");
        }
        if (!currency.equals(operationCurrency)) {
            throw new BusinessRuleException("La devise du compte est " + currency);
        }
    }

    // ---------- Evolution ----------

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.accountId();
        this.balance = event.initialBalance();
        this.currency = event.currency();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        this.balance = balance.add(event.amount());
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.balance = balance.subtract(event.amount());
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        this.status = event.toStatus();
    }
}
