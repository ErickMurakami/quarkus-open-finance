package dev.erickmurakami.openfinance.household.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import dev.erickmurakami.openfinance.household.domain.Household;
import dev.erickmurakami.openfinance.household.domain.HouseholdInvitation;
import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdRole;
import dev.erickmurakami.openfinance.household.dto.CreateHouseholdInvitationRequest;
import dev.erickmurakami.openfinance.household.dto.HouseholdInvitationResponse;
import dev.erickmurakami.openfinance.household.repository.HouseholdInvitationRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class HouseholdInvitationService {

    @Inject
    HouseholdInvitationRepository invitationRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @Inject
    AppUserRepository userRepository;

    @Transactional
    public HouseholdInvitationResponse create(SocialIdentityRequest identity,
       CreateHouseholdInvitationRequest request){
        AppUser inviter = userRepository.findByGoogleSubject(identity.sub())
            .orElseThrow(() -> new NotFoundException("Inviter not found!"));

        if(inviter.getStatus() != UserStatus.ACTIVE){
            throw new ForbiddenException("User is not active");
        }

        HouseholdMember householdMember = memberRepository.findActiveByUserId(inviter.getId())
            .orElseThrow(() -> new NotFoundException("Household not available"));

        if(householdMember.getRole() == HouseholdRole.MEMBER){
            throw new ForbiddenException("Only owners or Admins can invite members");
        }

        Household household = householdMember.getHousehold();

        Instant now = Instant.now();

        String invitedEmail = request.invitedEmail().trim().toLowerCase(Locale.ROOT);

        if(invitationRepository.findPendingByHouseholdIdAndInvitedEmail(household.getId(), invitedEmail).isPresent()){
            throw new ClientErrorException("A pending invitation already exists for this email, revoke it to generate another", 409);
        }

        String token = generateToken();
        String tokenHash = hashToken(token);

        HouseholdInvitation invitation = new HouseholdInvitation(
            household,
            invitedEmail,
            tokenHash,
            inviter,
            now,
            now.plus(5, ChronoUnit.HOURS)
            );
        invitationRepository.persist(invitation);
        return HouseholdInvitationResponse.fromDomain(invitation, token);
    }

    private String generateToken(){
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token){
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex){
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
