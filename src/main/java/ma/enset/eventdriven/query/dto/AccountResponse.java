package ma.enset.eventdriven.query.dto;

import ma.enset.eventdriven.common.enums.AccountStatus;
import ma.enset.eventdriven.query.entities.Account;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(String id, BigDecimal balance, String currency, AccountStatus status, Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getBalance(), account.getCurrency(),
                account.getStatus(), account.getCreatedAt());
    }
}
