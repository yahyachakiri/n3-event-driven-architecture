package ma.enset.eventdriven.command.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AddAccountRequest(@NotNull BigDecimal initialBalance, @NotBlank String currency) {
}
