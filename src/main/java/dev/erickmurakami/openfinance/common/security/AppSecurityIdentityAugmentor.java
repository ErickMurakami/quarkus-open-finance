package dev.erickmurakami.openfinance.common.security;

import java.util.List;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AppSecurityIdentityAugmentor implements SecurityIdentityAugmentor {

    @Inject
    AppUserRepository userRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @Override
    public Uni<SecurityIdentity> augment(SecurityIdentity identity, AuthenticationRequestContext context) {
        if (identity.isAnonymous()) {
            return Uni.createFrom().item(identity);
        }
        String sub = identity.getPrincipal().getName();

        return context.runBlocking(() -> enrich(identity, sub));
    }

    @Transactional
    SecurityIdentity enrich(SecurityIdentity identity, String subject) {
        return userRepository.findByGoogleSubject(subject)
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .map(u -> (SecurityIdentity) QuarkusSecurityIdentity.builder(identity)
                        .addAttribute("userId", u.getId())
                        .addAttribute("email", u.getEmail())
                        .addAttribute("memberships", loadMemberships(u))
                        .build())
                .orElse(identity);
    }

    private List<MembershipClaim> loadMemberships(AppUser user) {
        return memberRepository.listActiveByUserId(user.getId())
                .stream()
                .map(MembershipClaim::fromMember)
                .toList();
    }

}
