package dev.erickmurakami.openfinance.household.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.dto.HouseholdMemberResponse;
import dev.erickmurakami.openfinance.household.dto.HouseholdResponse;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class HouseholdMemberService {

    @Inject
    HouseholdMemberRepository repository;

    @Inject
    HouseholdAccessService accessService;

    public List<HouseholdMemberResponse> listMembers(SecurityIdentity identity, UUID householdId) {
        accessService.requireHouseholdManager(identity, householdId);
        return repository.listHouseholdMembers(householdId)
                .stream()
                .map(HouseholdMemberResponse::fromDomain)
                .toList();
    }

    public Optional<HouseholdResponse> findActiveHouseholdByUserId(UUID userId) {
        return repository.findActiveByUserId(userId)
                .map(m -> HouseholdResponse.fromDomain(m.getHousehold()));
    }

    public boolean isActiveMember(UUID userId) {
        return repository.findActiveByUserId(userId).isPresent();
    }

}
