package ma.enset.eventdriven.query.handlers;

import ma.enset.eventdriven.common.enums.AccountStatus;
import ma.enset.eventdriven.common.enums.OperationType;
import ma.enset.eventdriven.common.events.AccountActivatedEvent;
import ma.enset.eventdriven.common.events.AccountCreatedEvent;
import ma.enset.eventdriven.common.events.AccountCreditedEvent;
import ma.enset.eventdriven.common.events.AccountDebitedEvent;
import ma.enset.eventdriven.common.events.AccountStatusUpdatedEvent;
import ma.enset.eventdriven.query.dto.OperationResponse;
import ma.enset.eventdriven.query.entities.Account;
import ma.enset.eventdriven.query.entities.AccountOperation;
import ma.enset.eventdriven.query.queries.GetAccountStatementQuery;
import ma.enset.eventdriven.query.repositories.AccountOperationRepository;
import ma.enset.eventdriven.query.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

/** Projette les événements de l'Event Store dans la base de lecture. */
@Component
@ProcessingGroup("account-projection")
@RequiredArgsConstructor
@Transactional
public class AccountEventHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    @EventHandler
    public void on(AccountCreatedEvent event, @Timestamp Instant timestamp) {
        accountRepository.save(new Account(event.accountId(), event.initialBalance(), event.currency(),
                event.status(), timestamp));
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        updateStatus(event.accountId(), event.status());
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        updateStatus(event.accountId(), event.toStatus());
    }

    @EventHandler
    public void on(AccountCreditedEvent event, @Timestamp Instant timestamp) {
        Account account = findAccount(event.accountId());
        account.setBalance(account.getBalance().add(event.amount()));
        saveOperation(account, OperationType.CREDIT, event.amount(), timestamp);
    }

    @EventHandler
    public void on(AccountDebitedEvent event, @Timestamp Instant timestamp) {
        Account account = findAccount(event.accountId());
        account.setBalance(account.getBalance().subtract(event.amount()));
        saveOperation(account, OperationType.DEBIT, event.amount(), timestamp);
    }

    private void updateStatus(String accountId, AccountStatus status) {
        findAccount(accountId).setStatus(status);
    }

    private void saveOperation(Account account, OperationType type, BigDecimal amount, Instant timestamp) {
        AccountOperation operation = operationRepository.save(new AccountOperation(type, amount, timestamp, account));
        // Pousse l'opération vers les clients abonnés à ce compte (endpoint watch).
        queryUpdateEmitter.emit(GetAccountStatementQuery.class,
                query -> query.accountId().equals(account.getId()),
                OperationResponse.from(operation));
    }

    private Account findAccount(String accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalStateException("Compte absent de la base de lecture : " + accountId));
    }
}
