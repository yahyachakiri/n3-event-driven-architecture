package ma.enset.eventdriven.command.dto;

import ma.enset.eventdriven.common.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull AccountStatus status) {
}
