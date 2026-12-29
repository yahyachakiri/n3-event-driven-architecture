package ma.enset.eventdriven.query.handlers;

import ma.enset.eventdriven.common.exceptions.ErrorCode;
import ma.enset.eventdriven.query.dto.AccountListResponse;
import ma.enset.eventdriven.query.dto.AccountResponse;
import ma.enset.eventdriven.query.dto.AccountStatementResponse;
import ma.enset.eventdriven.query.dto.OperationResponse;
import ma.enset.eventdriven.query.entities.Account;
import ma.enset.eventdriven.query.queries.GetAccountStatementQuery;
import ma.enset.eventdriven.query.queries.GetAllAccountsQuery;
import ma.enset.eventdriven.query.repositories.AccountOperationRepository;
import ma.enset.eventdriven.query.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryExecutionException;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountQueryHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    @QueryHandler
    public AccountListResponse handle(GetAllAccountsQuery query) {
        return new AccountListResponse(accountRepository.findAll().stream().map(AccountResponse::from).toList());
    }

    @QueryHandler
    public AccountStatementResponse handle(GetAccountStatementQuery query) {
        Account account = accountRepository.findById(query.accountId())
                .orElseThrow(() -> new QueryExecutionException("Compte introuvable", null, ErrorCode.NOT_FOUND));
        return new AccountStatementResponse(AccountResponse.from(account),
                operationRepository.findByAccountIdOrderByIdAsc(account.getId()).stream()
                        .map(OperationResponse::from).toList());
    }
}
