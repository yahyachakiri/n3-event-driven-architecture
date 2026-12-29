package ma.enset.eventdriven.query.dto;

import ma.enset.eventdriven.common.enums.OperationType;
import ma.enset.eventdriven.query.entities.AccountOperation;

import java.math.BigDecimal;
import java.time.Instant;

public record OperationResponse(Long id, OperationType type, BigDecimal amount, Instant date) {

    public static OperationResponse from(AccountOperation operation) {
        return new OperationResponse(operation.getId(), operation.getType(), operation.getAmount(), operation.getDate());
    }
}
