package dev.erickmurakami.openfinance.identity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.gradle.internal.impldep.javax.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.erickmurakami.openfinance.household.dto.HouseholdRequest;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdRepository;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.validation.ConstraintViolationException;

@QuarkusTest
class SocialLoginServiceTest {

    @Inject
    SocialLoginService socialLoginService;

    @Inject
    AppUserRepository appUserRepository;

    @Inject
    HouseholdRepository householdRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @BeforeEach
    void cleanDatabase(){
        QuarkusTransaction.requiringNew().run(() ->{
            memberRepository.deleteAll();
            householdRepository.deleteAll();
            appUserRepository.deleteAll();
        });
    }

    @Test
    void firstLoginCreatesHouseholdAndOwner(){
        var identity = new SocialIdentityRequest(
            "google-subject-1",
            "test@example.com",
            "Test User",
            true
        );

        var household = new HouseholdRequest(
            "Test Household",
            "BRL",
            "America/Sao_Paulo"
        );

        var response = socialLoginService.login(identity, household);

        assertEquals("Test Household", response.household().name());
        assertEquals(1, appUserRepository.count());
        assertEquals(1, householdRepository.count());
        assertEquals(1, memberRepository.count());
    }

    @Test
    void firstLoginWithInvalidFieldsShouldFailWithConstraintValidation(){
        var identity = new SocialIdentityRequest(
            "google-subject-1",
            "test@example.com",
            "Test User",
            true
        );

        var household = new HouseholdRequest(
            "Test Household",
            "BRLSE",
            "America/Sao_Paulo"
        );

        ConstraintViolationException ex = assertThrows(ConstraintViolationException.class,()-> socialLoginService.login(identity, household));
        assertEquals(1, ex.getConstraintViolations().size());
        assertEquals("currencyCode", ex.getConstraintViolations()
            .iterator()
            .next()
            .getPropertyPath()
            .toString()
        );

        assertEquals(0, appUserRepository.count());
        assertEquals(0, householdRepository.count());
        assertEquals(0, memberRepository.count());
    }

}
