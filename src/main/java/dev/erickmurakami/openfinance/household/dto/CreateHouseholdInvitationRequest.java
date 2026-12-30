package dev.erickmurakami.openfinance.household.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateHouseholdInvitationRequest(
        @NotBlank String invitedEmail) {
}
