package dev.erickmurakami.openfinance.household.dto;

import java.time.Instant;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdInvitation;
import dev.erickmurakami.openfinance.household.domain.HouseholdInvitationStatus;
import dev.erickmurakami.openfinance.identity.dto.AppUserResponse;

public record HouseholdInvitationResponse(
        UUID id,
        UUID householdId,
        String invitedEmail,
        String token,
        HouseholdInvitationStatus status,
        AppUserResponse invitedBy,
        Instant createdAt,
        Instant expiresAt,
        Instant acceptedAt,
        AppUserResponse acceptedBy,
        Instant revokedAt,
        AppUserResponse revokedBy,
        Instant updatedAt,
        Instant rejectedAt) {
    public static HouseholdInvitationResponse fromDomain(HouseholdInvitation invitation, String tokenRaw) {
        return new HouseholdInvitationResponse(
                invitation.getId(),
                invitation.getHousehold().getId(),
                invitation.getInvitedEmail(),
                tokenRaw,
                invitation.getStatus(),
                AppUserResponse.fromDomain(invitation.getInvitedBy()),
                invitation.getCreatedAt(),
                invitation.getExpiresAt(),
                invitation.getAcceptedAt(),
                invitation.getAcceptedBy() == null ? null : AppUserResponse.fromDomain(invitation.getAcceptedBy()),
                invitation.getRevokedAt(),
                invitation.getRevokedBy() == null ? null : AppUserResponse.fromDomain(invitation.getRevokedBy()),
                invitation.getUpdatedAt(),
                invitation.getRejectedAt());
    }

    public static HouseholdInvitationResponse fromDomain(HouseholdInvitation invitation) {
        return fromDomain(invitation, null);
    }
}
