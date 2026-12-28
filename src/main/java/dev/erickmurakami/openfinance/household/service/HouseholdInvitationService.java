package dev.erickmurakami.openfinance.household.service;

import dev.erickmurakami.openfinance.household.dto.CreateHouseholdInvitationRequest;
import dev.erickmurakami.openfinance.household.dto.HouseholdInvitationResponse;
import dev.erickmurakami.openfinance.household.repository.HouseholdInvitationRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class HouseholdInvitationService {

    @Inject
    HouseholdInvitationRepository invitationRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @Transactional
    public HouseholdInvitationResponse create(SocialIdentityRequest identity,
       CreateHouseholdInvitationRequest request){


           return new HouseholdInvitationResponse();
    }
}
