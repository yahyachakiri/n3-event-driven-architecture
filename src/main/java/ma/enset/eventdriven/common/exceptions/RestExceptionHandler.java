package ma.enset.eventdriven.common.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(CommandExecutionException.class)
    public ProblemDetail handleCommand(CommandExecutionException e) {
        if (ErrorCode.BUSINESS_RULE.equals(e.getDetails().orElse(null))) {
            return problem(HttpStatus.CONFLICT, e.getMessage());
        }
        // Avec Axon Server, AggregateNotFoundException arrive sous cette forme.
        if (e.getMessage() != null && e.getMessage().contains("not found in the event store")) {
            return problem(HttpStatus.NOT_FOUND, "Compte introuvable");
        }
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    @ExceptionHandler(AggregateNotFoundException.class)
    public ProblemDetail handleAggregateNotFound(AggregateNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Compte introuvable");
    }

    @ExceptionHandler(QueryExecutionException.class)
    public ProblemDetail handleQuery(QueryExecutionException e) {
        if (ErrorCode.NOT_FOUND.equals(e.getDetails().orElse(null))) {
            return problem(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String detail) {
        return ProblemDetail.forStatusAndDetail(status, String.valueOf(detail));
    }
}
