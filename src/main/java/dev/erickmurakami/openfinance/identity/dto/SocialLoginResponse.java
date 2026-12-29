package dev.erickmurakami.openfinance.identity.dto;

import dev.erickmurakami.openfinance.household.dto.HouseholdResponse;

public record SocialLoginResponse(
        AppUserResponse user,
        HouseholdResponse household,
        boolean firstLogin) {
}
