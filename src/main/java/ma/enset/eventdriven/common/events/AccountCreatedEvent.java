package ma.enset.eventdriven.common.events;

import ma.enset.eventdriven.common.enums.AccountStatus;

import java.math.BigDecimal;

public record AccountCreatedEvent(String accountId, BigDecimal initialBalance, String currency, AccountStatus status) {
}
