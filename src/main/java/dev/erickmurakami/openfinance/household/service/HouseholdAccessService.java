package dev.erickmurakami.openfinance.household.service;

import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdRole;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import io.quarkus.security.ForbiddenException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class HouseholdAccessService {

    @Inject
    AppUserRepository userRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    public MembershipContext requireHouseholdManager(SocialIdentityRequest identity, UUID householdId) {
        requireSocialIdentity(identity);
        AppUser user = userRepository.findByGoogleSubject(identity.sub())
                .orElseThrow(() -> new NotFoundException("Household not found"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ForbiddenException("User is not active");
        }
        HouseholdMember member = memberRepository.findActiveByUserIdAndHouseholdId(user.getId(), householdId)
                .orElseThrow(() -> new NotFoundException("Household not found"));
        if (member.getRole() == HouseholdRole.MEMBER) {
            throw new ForbiddenException("Only owners or admins can perform this action");
        }

        return new MembershipContext(user, member);
    }

    private void requireSocialIdentity(SocialIdentityRequest identity) {
        if (identity == null ||
                identity.email() == null ||
                identity.email().isBlank() ||
                identity.sub() == null ||
                identity.sub().isBlank() ||
                !identity.emailVerified()) {
            throw new ForbiddenException("Invalid social Identity");
        }
    }

}
