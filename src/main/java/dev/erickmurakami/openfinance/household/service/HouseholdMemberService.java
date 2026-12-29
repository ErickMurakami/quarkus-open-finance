package dev.erickmurakami.openfinance.household.service;

import java.util.Optional;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.dto.HouseholdResponse;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class HouseholdMemberService {

    @Inject
    HouseholdMemberRepository repository;

    public Optional<HouseholdResponse> findActiveHouseholdByUserId(UUID userId) {
        return repository.findActiveByUserId(userId)
                .map(m -> HouseholdResponse.fromDomain(m.getHousehold()));
    }

    public boolean isActiveMember(UUID userId) {
        return repository.findActiveByUserId(userId).isPresent();
    }

}
