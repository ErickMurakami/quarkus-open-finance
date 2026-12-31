package dev.erickmurakami.openfinance.household.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.erickmurakami.openfinance.household.domain.Household;
import dev.erickmurakami.openfinance.household.domain.HouseholdInvitation;
import dev.erickmurakami.openfinance.household.domain.HouseholdInvitationStatus;
import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdMemberStatus;
import dev.erickmurakami.openfinance.household.domain.HouseholdRole;
import dev.erickmurakami.openfinance.household.repository.HouseholdInvitationRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdRepository;
import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;

@QuarkusTest
public class HouseholdInvitationServiceTest {

    @Inject
    HouseholdInvitationService householdInvitationService;

    @Inject
    HouseholdInvitationRepository invitationRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @Inject
    HouseholdRepository householdRepository;

    @Inject
    AppUserRepository appUserRepository;

    @BeforeEach
    void cleanDatabase() {
        QuarkusTransaction.requiringNew().run(() -> {
            invitationRepository.deleteAll();
            memberRepository.deleteAll();
            householdRepository.deleteAll();
            appUserRepository.deleteAll();
        });
    }

    @Test
    void expiredTokenAcceptShouldThrowConflict() {
        Instant now = Instant.now();
        seedInvitation("invitee@example.com",
                "expired-token",
                now.minus(6, ChronoUnit.HOURS),
                now.minus(1, ChronoUnit.HOURS));

        ClientErrorException ex = assertThrows(
                ClientErrorException.class, () -> householdInvitationService.accept(identity("google-sub-invitee",
                        "invitee@example.com"), "expired-token"));

        assertEquals(409, ex.getResponse().getStatus());
        assertEquals(1, memberRepository.count());
        assertEquals(1, appUserRepository.count());
        assertEquals(HouseholdInvitationStatus.PENDING,
                invitationRepository.listAll().getFirst().getStatus());
    }

    @Test
    void wrongEmailShouldThrowNotFound() {
        Instant now = Instant.now();
        seedInvitation("invitee@example.com",
                "valid-token",
                now,
                now.plus(5, ChronoUnit.HOURS));

        NotFoundException ex = assertThrows(
                NotFoundException.class, () -> householdInvitationService.accept(identity("google-sub-invitee",
                        "invitee@mail.com"), "valid-token"));

        assertEquals(404, ex.getResponse().getStatus());
        assertEquals(1, memberRepository.count());
        assertEquals(1, appUserRepository.count());
        assertEquals(HouseholdInvitationStatus.PENDING,
                invitationRepository.listAll().getFirst().getStatus());
    }

    private void seedInvitation(String invitedEmail, String rawToken, Instant createdAt, Instant expiresAt) {
        QuarkusTransaction.requiringNew().run(() -> {
            AppUser owner = new AppUser(
                    "google-subject-owner",
                    "owner@gmail.com",
                    "Owner",
                    UserStatus.ACTIVE);
            appUserRepository.persist(owner);

            Household household = new Household(
                    "test",
                    "BRL",
                    "America/Sao_Paulo");
            householdRepository.persist(household);

            HouseholdMember membership = new HouseholdMember(
                    household,
                    owner,
                    HouseholdRole.OWNER,
                    HouseholdMemberStatus.ACTIVE);
            memberRepository.persist(membership);

            HouseholdInvitation invitation = new HouseholdInvitation(
                    household,
                    invitedEmail,
                    sha256(rawToken),
                    owner,
                    createdAt,
                    expiresAt);
            invitationRepository.persist(invitation);
        });
    }

    private SocialIdentityRequest identity(String sub, String email) {
        return new SocialIdentityRequest(
                sub,
                email,
                "Invitee User",
                true);
    }

    private String sha256(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
