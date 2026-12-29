package ma.enset.eventdriven.common.events;

import ma.enset.eventdriven.common.enums.AccountStatus;

public record AccountActivatedEvent(String accountId, AccountStatus status) {
}
