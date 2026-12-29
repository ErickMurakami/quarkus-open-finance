package dev.erickmurakami.openfinance.household.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdMemberStatus;
import dev.erickmurakami.openfinance.household.domain.HouseholdRole;

public record HouseholdMemberResponse(
        UUID id,
        UUID userId,
        String name,
        String email,
        HouseholdRole role,
        HouseholdMemberStatus status,
        LocalDateTime joinedAt) {
    public static HouseholdMemberResponse fromDomain(HouseholdMember member) {
        return new HouseholdMemberResponse(
                member.getId(),
                member.getUser().getId(),
                member.getUser().getName(),
                member.getUser().getEmail(),
                member.getRole(),
                member.getStatus(),
                member.getJoinedAt());
    }
}
