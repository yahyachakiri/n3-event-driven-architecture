package ma.enset.eventdriven.command.dto;

import java.time.Instant;

public record StoredEventResponse(long sequenceNumber, String type, Instant timestamp, Object payload) {
}
