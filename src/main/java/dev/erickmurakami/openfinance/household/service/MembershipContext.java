package dev.erickmurakami.openfinance.household.service;

import dev.erickmurakami.openfinance.household.domain.Household;
import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.identity.domain.AppUser;

public record MembershipContext(AppUser inviter, HouseholdMember membership) {
    public Household household() {
        return membership.getHousehold();
    }
}
