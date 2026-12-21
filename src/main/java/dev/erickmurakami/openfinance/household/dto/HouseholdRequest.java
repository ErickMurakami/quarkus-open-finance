package dev.erickmurakami.openfinance.household.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HouseholdRequest(
    @NotBlank
    String name,
    @NotBlank
    @Size(max = 3)
    String currencyCode,
    @NotBlank
    String timezone
) {
}
