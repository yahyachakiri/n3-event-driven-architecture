package ma.enset.eventdriven.command.controllers;

import ma.enset.eventdriven.command.commands.AddAccountCommand;
import ma.enset.eventdriven.command.commands.CreditAccountCommand;
import ma.enset.eventdriven.command.commands.DebitAccountCommand;
import ma.enset.eventdriven.command.commands.UpdateAccountStatusCommand;
import ma.enset.eventdriven.command.dto.AddAccountRequest;
import ma.enset.eventdriven.command.dto.OperationRequest;
import ma.enset.eventdriven.command.dto.StoredEventResponse;
import ma.enset.eventdriven.command.dto.UpdateStatusRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/accounts")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    /** Retourne l'identifiant du compte créé. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompletableFuture<String> addAccount(@Valid @RequestBody AddAccountRequest request) {
        return commandGateway.send(new AddAccountCommand(
                UUID.randomUUID().toString(), request.initialBalance(), request.currency()));
    }

    @PostMapping("/credit")
    public CompletableFuture<Void> credit(@Valid @RequestBody OperationRequest request) {
        return commandGateway.send(new CreditAccountCommand(
                request.accountId(), request.amount(), request.currency()));
    }

    @PostMapping("/debit")
    public CompletableFuture<Void> debit(@Valid @RequestBody OperationRequest request) {
        return commandGateway.send(new DebitAccountCommand(
                request.accountId(), request.amount(), request.currency()));
    }

    @PutMapping("/{accountId}/status")
    public CompletableFuture<Void> updateStatus(@PathVariable String accountId,
                                                @Valid @RequestBody UpdateStatusRequest request) {
        return commandGateway.send(new UpdateAccountStatusCommand(accountId, request.status()));
    }

    /** Contenu de l'Event Store pour un compte (utile pour la démonstration). */
    @GetMapping("/{accountId}/events")
    public List<StoredEventResponse> events(@PathVariable String accountId) {
        List<StoredEventResponse> events = new ArrayList<>();
        eventStore.readEvents(accountId).forEachRemaining(message -> events.add(new StoredEventResponse(
                message.getSequenceNumber(),
                message.getPayloadType().getSimpleName(),
                message.getTimestamp(),
                message.getPayload())));
        return events;
    }
}
