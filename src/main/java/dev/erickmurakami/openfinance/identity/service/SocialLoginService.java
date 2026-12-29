package dev.erickmurakami.openfinance.identity.service;

import dev.erickmurakami.openfinance.household.dto.HouseholdRequest;
import dev.erickmurakami.openfinance.household.dto.HouseholdResponse;
import dev.erickmurakami.openfinance.household.service.HouseholdMemberService;
import dev.erickmurakami.openfinance.household.service.HouseholdService;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.dto.AppUserResponse;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.dto.SocialLoginResponse;
import io.quarkus.security.ForbiddenException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class SocialLoginService {

    @Inject
    AppUserService userService;

    @Inject
    HouseholdService householdService;

    @Inject
    HouseholdMemberService memberService;

    @Transactional
    public SocialLoginResponse login(SocialIdentityRequest identity, HouseholdRequest householdRequest) {
        validate(identity);
        var existing = userService.findByGoogleSubject(identity.sub());

        if (existing.isPresent()) {
            AppUserResponse user = existing.get();

            if (user.status() != UserStatus.ACTIVE) {
                throw new ForbiddenException("User is not active");
            }

            HouseholdResponse household = memberService.findActiveHouseholdByUserId(user.id())
                    .orElseThrow(() -> new ForbiddenException("User is not an active household member"));

            if (!memberService.isActiveMember(user.id())) {
                throw new ForbiddenException("User is not an active household member");
            }

            return new SocialLoginResponse(user, household, false);
        }

        householdService.lockBootstrap();

        if (householdService.existsAnyHousehold()) {
            throw new ForbiddenException("User is not authorized");
        }

        householdService.validateHouseholdRequest(householdRequest);

        AppUserResponse user = userService.create(identity);

        HouseholdResponse household = householdService.create(householdRequest, user.id());

        return new SocialLoginResponse(user, household, true);
    }

    private void validate(SocialIdentityRequest id) {
        if (id == null
                || id.sub() == null
                || id.sub().isBlank()
                || id.email() == null
                || id.email().isBlank()
                || id.name() == null
                || id.name().isBlank()
                || !id.emailVerified()) {
            throw new ForbiddenException("Invalid social identity");
        }
    }
}
