package dev.erickmurakami.openfinance.identity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.erickmurakami.openfinance.household.domain.HouseholdRole;
import dev.erickmurakami.openfinance.household.dto.HouseholdRequest;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdRepository;
import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.dto.SocialLoginResponse;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.security.ForbiddenException;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.BadRequestException;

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
    void firstLoginCreatesUserHouseholdAndOwner(){
        var response = socialLoginService.login(identity(), validHousehold());

        assertEquals("Test Household", response.household().name());
        assertEquals(HouseholdRole.OWNER, memberRepository.listAll().getFirst().getRole());
        assertEquals(1, appUserRepository.count());
        assertEquals(1, householdRepository.count());
        assertEquals(1, memberRepository.count());
    }

    @Test
    void firstLoginWithInvalidFieldsShouldFailWithConstraintViolation(){
        ConstraintViolationException ex = assertThrows(ConstraintViolationException.class,()->
            socialLoginService.login(identity(), invalidHousehold()));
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

    @Test
    void existingMemberLoginIgnoresInvalidHouseholdBody(){
        socialLoginService.login(identity(), validHousehold());

        var response = socialLoginService.login(identity(), invalidHousehold());

        assertEquals("Test Household", response.household().name());
        assertEquals(1, appUserRepository.count());
        assertEquals(1, householdRepository.count());
        assertEquals(1, memberRepository.count());
    }

    @Test
    void firstLoginWithoutHouseholdShouldFailWithBadRequest(){
        BadRequestException ex = assertThrows(BadRequestException.class,() ->
            socialLoginService.login(identity(), null)
        );

        assertEquals(400, ex.getResponse().getStatus());

        assertEquals(0, appUserRepository.count());
        assertEquals(0, householdRepository.count());
        assertEquals(0, memberRepository.count());
    }

    @Test
    void existingMemberLoginWithoutBodySucceeds(){
        socialLoginService.login(identity(), validHousehold());

        var response = socialLoginService.login(identity(), null);

        assertEquals("Test Household", response.household().name());
        assertEquals(1, appUserRepository.count());
        assertEquals(1, householdRepository.count());
        assertEquals(1, memberRepository.count());
    }

    @Test
    void invalidIdentityFailsWithForbidden(){
        assertThrows(ForbiddenException.class, () ->
            socialLoginService.login(new SocialIdentityRequest(null, "test@example.com", "Test User", true), validHousehold())
        );

        assertEquals(0, appUserRepository.count());
        assertEquals(0, householdRepository.count());
        assertEquals(0, memberRepository.count());
    }

    @Test
    void unknownIdentityCannotLoginWhenHouseholdAlreadyExists(){
        socialLoginService.login(identity(), validHousehold());

        assertThrows(ForbiddenException.class, () ->
            socialLoginService.login(unknownIdentity(), validHousehold())
        );

        assertEquals(1, appUserRepository.count());
        assertEquals(1, householdRepository.count());
        assertEquals(1, memberRepository.count());
    }

    @Test
    void inactiveUserCannotLogin(){
        QuarkusTransaction.requiringNew().run(()->
            appUserRepository.persist(new AppUser(
                "google-subject-1",
                "test@example.com",
                "Test User",
                UserStatus.INACTIVE
            ))
        );

        assertThrows(ForbiddenException.class, () ->
            socialLoginService.login(identity(), validHousehold())
        );

        assertEquals(1, appUserRepository.count());
        assertEquals(0, householdRepository.count());
        assertEquals(0, memberRepository.count());
    }

    @Test
    void concurrentFirstLoginsCreateOnlyOneHousehold() throws Exception{
        var start = new CountDownLatch(1);

        Callable<Object> firstLogin = () -> {
            start.await();
            try{
                return socialLoginService.login(identity(), validHousehold());
            } catch (RuntimeException ex){
                return ex;
            }
        };

        Callable<Object> secondLogin = () ->{
            start.await();
            try{
                return socialLoginService.login(unknownIdentity(), validHousehold());
            } catch (RuntimeException ex){
                return ex;
            }
        };

        try (var executor = Executors.newFixedThreadPool(2)){
            var first = executor.submit(firstLogin);
            var second = executor.submit(secondLogin);

            start.countDown();

            var results = List.of(
                first.get(10, TimeUnit.SECONDS),
                second.get(10, TimeUnit.SECONDS)
            );

            assertEquals(1, results.stream().filter(SocialLoginResponse.class::isInstance).count());
            assertEquals(1, results.stream().filter(ForbiddenException.class::isInstance).count());
        }
        assertEquals(1, appUserRepository.count());
        assertEquals(1, householdRepository.count());
        assertEquals(1, memberRepository.count());
    }

    private SocialIdentityRequest identity(){
        return new SocialIdentityRequest(
            "google-subject-1",
            "test@example.com",
            "Test User",
            true
        );
    }

    private SocialIdentityRequest unknownIdentity(){
        return  new SocialIdentityRequest(
            "google-subject-2",
            "unknown@example.com",
            "Unknown User",
            true
        );
    }

    private HouseholdRequest validHousehold(){
        return new HouseholdRequest(
            "Test Household",
            "BRL",
            "America/Sao_Paulo"
        );
    }

    private HouseholdRequest invalidHousehold(){
        return new HouseholdRequest(
            "Test Household",
            "BRLSE",
            "America/Sao_Paulo"
        );
    }
}
