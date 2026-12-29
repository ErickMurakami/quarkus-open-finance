package dev.erickmurakami.openfinance.common.security;

import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdRole;

public record MembershipClaim(UUID userId, UUID householdId, UUID membershipId, HouseholdRole role) {
    public static MembershipClaim fromMember(HouseholdMember member) {
        return new MembershipClaim(
                member.getUser().getId(),
                member.getHousehold().getId(),
                member.getId(),
                member.getRole());
    }
}
