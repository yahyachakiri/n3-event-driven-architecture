package ma.enset.eventdriven.common.events;

import ma.enset.eventdriven.common.enums.AccountStatus;

public record AccountStatusUpdatedEvent(String accountId, AccountStatus fromStatus, AccountStatus toStatus) {
}
