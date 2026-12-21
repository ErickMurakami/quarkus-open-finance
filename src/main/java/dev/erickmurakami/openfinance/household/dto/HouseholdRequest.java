package dev.erickmurakami.openfinance.household.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record HouseholdRequest(
    @NotBlank
    @Size(max = 120)
    String name,
    @NotBlank
    @Pattern(regexp = "(?i)^[A-Z]{3}$")
    String currencyCode,
    @NotBlank
    @Size(max = 64)
    String timezone
) {
}
