package dev.erickmurakami.openfinance.household.dto;

import jakarta.validation.constraints.NotBlank;

public record HouseholdInvitationTokenRequest(
        @NotBlank String token) {
}
