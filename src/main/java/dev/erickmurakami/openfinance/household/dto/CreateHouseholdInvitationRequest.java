package dev.erickmurakami.openfinance.household.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record CreateHouseholdInvitationRequest(
    @NotBlank
    String invitedEmail,
    @NotBlank
    UUID householdId
) {
}
