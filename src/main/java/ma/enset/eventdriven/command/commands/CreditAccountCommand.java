package ma.enset.eventdriven.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

public record CreditAccountCommand(@TargetAggregateIdentifier String accountId, BigDecimal amount, String currency) {
}
