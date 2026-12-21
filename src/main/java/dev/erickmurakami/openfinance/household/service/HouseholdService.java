package dev.erickmurakami.openfinance.household.service;

import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.Household;
import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdMemberStatus;
import dev.erickmurakami.openfinance.household.domain.HouseholdRole;
import dev.erickmurakami.openfinance.household.dto.HouseholdRequest;
import dev.erickmurakami.openfinance.household.dto.HouseholdResponse;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdRepository;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class HouseholdService {

    @Inject
    HouseholdRepository householdRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @Inject
    AppUserRepository userRepository;

    public HouseholdResponse findFirst(){
        return householdRepository.findFirst()
            .map(HouseholdResponse::fromDomain)
            .orElseThrow(() -> new RuntimeException("Household not found"));
    }

    @Transactional
    public HouseholdResponse create(HouseholdRequest request, UUID ownerId){
        var user = userRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        Household household = new Household(request.name(), request.currencyCode().toUpperCase(), request.timezone());
        householdRepository.persist(household);
        HouseholdMember member = new HouseholdMember(household, user, HouseholdRole.OWNER, HouseholdMemberStatus.ACTIVE);
        memberRepository.persist(member);
        return HouseholdResponse.fromDomain(household);
    }
}
