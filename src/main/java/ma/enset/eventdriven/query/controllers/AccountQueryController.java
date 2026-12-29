package ma.enset.eventdriven.query.controllers;

import ma.enset.eventdriven.query.dto.AccountListResponse;
import ma.enset.eventdriven.query.dto.AccountResponse;
import ma.enset.eventdriven.query.dto.AccountStatementResponse;
import ma.enset.eventdriven.query.dto.OperationResponse;
import ma.enset.eventdriven.query.queries.GetAccountStatementQuery;
import ma.enset.eventdriven.query.queries.GetAllAccountsQuery;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/accounts")
@RequiredArgsConstructor
public class AccountQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<AccountResponse>> getAllAccounts() {
        return queryGateway.query(new GetAllAccountsQuery(), ResponseTypes.instanceOf(AccountListResponse.class))
                .thenApply(AccountListResponse::accounts);
    }

    @GetMapping("/{accountId}/statement")
    public CompletableFuture<AccountStatementResponse> getStatement(@PathVariable String accountId) {
        return queryGateway.query(new GetAccountStatementQuery(accountId),
                ResponseTypes.instanceOf(AccountStatementResponse.class));
    }

    /** Server-Sent Events : l'historique, puis chaque nouvelle opération en temps réel. */
    @GetMapping(value = "/{accountId}/watch", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<OperationResponse> watch(@PathVariable String accountId) {
        SubscriptionQueryResult<AccountStatementResponse, OperationResponse> result = queryGateway.subscriptionQuery(
                new GetAccountStatementQuery(accountId),
                ResponseTypes.instanceOf(AccountStatementResponse.class),
                ResponseTypes.instanceOf(OperationResponse.class));
        return result.initialResult()
                .flatMapIterable(AccountStatementResponse::operations)
                .concatWith(result.updates())
                // Une opération peut arriver à la fois dans l'historique et dans les mises à jour.
                .distinct(OperationResponse::id)
                .doFinally(signal -> result.cancel());
    }
}
