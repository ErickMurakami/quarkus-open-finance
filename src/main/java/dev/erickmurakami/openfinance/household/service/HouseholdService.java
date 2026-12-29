package dev.erickmurakami.openfinance.household.service;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Currency;
import java.util.Locale;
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
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class HouseholdService {

    @Inject
    HouseholdRepository householdRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @Inject
    AppUserRepository userRepository;

    @Inject
    Validator validator;

    public boolean existsAnyHousehold() {
        return householdRepository.existsAnyHousehold();
    }

    @Transactional
    public HouseholdResponse create(HouseholdRequest request, UUID ownerId) {
        var user = userRepository.findByIdOptional(ownerId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        String currencyCode = validateCurrencyCode(request.currencyCode());
        validateTimezone(request.timezone());
        Household household = new Household(request.name(), currencyCode, request.timezone());
        householdRepository.persist(household);
        HouseholdMember member = new HouseholdMember(household, user, HouseholdRole.OWNER,
                HouseholdMemberStatus.ACTIVE);
        memberRepository.persist(member);
        return HouseholdResponse.fromDomain(household);
    }

    private String validateCurrencyCode(String currencyCode) {
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new BadRequestException("Currency code is required");
        }

        String normalized = currencyCode.toUpperCase(Locale.ROOT);

        try {
            Currency.getInstance(normalized);
            return normalized;
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid ISO 4217 currency code");
        }
    }

    private void validateTimezone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            throw new BadRequestException("Timezone is required");
        }

        try {
            ZoneId.of(timezone);
        } catch (DateTimeException ex) {
            throw new BadRequestException("Invalid timezone");
        }
    }

    public void lockBootstrap() {
        householdRepository.lockBootstrap();
    }

    public void validateHouseholdRequest(HouseholdRequest request) {
        if (request == null) {
            throw new BadRequestException("Household information is required");
        }

        var violations = validator.validate(request);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
