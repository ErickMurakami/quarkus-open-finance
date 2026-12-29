package dev.erickmurakami.openfinance.household.dto;

import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.Household;

public record HouseholdResponse(
        UUID id,
        String name,
        String currencyCode,
        String timezone) {
    public static HouseholdResponse fromDomain(Household household) {
        return new HouseholdResponse(
                household.getId(),
                household.getName(),
                household.getCurrencyCode(),
                household.getTimezone());
    }
}
