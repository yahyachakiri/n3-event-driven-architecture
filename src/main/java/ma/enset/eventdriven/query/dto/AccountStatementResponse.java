package ma.enset.eventdriven.query.dto;

import java.util.List;

public record AccountStatementResponse(AccountResponse account, List<OperationResponse> operations) {
}
