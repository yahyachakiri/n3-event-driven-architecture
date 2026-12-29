package ma.enset.eventdriven.common.events;

import java.math.BigDecimal;

public record AccountDebitedEvent(String accountId, BigDecimal amount, String currency) {
}
