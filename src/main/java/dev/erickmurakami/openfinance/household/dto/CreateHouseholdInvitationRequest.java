package dev.erickmurakami.openfinance.household.dto;

import java.util.UUID;

public record CreateHouseholdInvitationRequest(
    String invitedEmail,
    UUID householdId
) {
}
