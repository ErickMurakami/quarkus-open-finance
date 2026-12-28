package dev.erickmurakami.openfinance.household.dto;

import java.time.Instant;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdInvitationStatus;
import dev.erickmurakami.openfinance.identity.dto.AppUserResponse;

public record HouseholdInvitationResponse(
    UUID id,
    HouseholdResponse household,
    String invitedEmail,
    String tokenHash,
    HouseholdInvitationStatus status,
    AppUserResponse invitedBy,
    Instant createdAt,
    Instant expiresAt,
    Instant acceptedAt,
    AppUserResponse acceptedBy,
    Instant revokedAt,
    AppUserResponse revokedBy,
    Instant updatedAt,
    Instant rejectedAt
) {
}
