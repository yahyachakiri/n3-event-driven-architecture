package ma.enset.eventdriven.command.commands;

import ma.enset.eventdriven.common.enums.AccountStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateAccountStatusCommand(@TargetAggregateIdentifier String accountId, AccountStatus status) {
}
