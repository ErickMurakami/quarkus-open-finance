package dev.erickmurakami.openfinance.household.service;

import dev.erickmurakami.openfinance.household.domain.Household;
import dev.erickmurakami.openfinance.household.domain.HouseholdInvitation;
import dev.erickmurakami.openfinance.household.domain.HouseholdInvitationStatus;
import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdMemberStatus;
import dev.erickmurakami.openfinance.household.domain.HouseholdRole;
import dev.erickmurakami.openfinance.household.dto.CreateHouseholdInvitationRequest;
import dev.erickmurakami.openfinance.household.dto.HouseholdInvitationResponse;
import dev.erickmurakami.openfinance.household.dto.HouseholdResponse;
import dev.erickmurakami.openfinance.household.repository.HouseholdInvitationRepository;
import dev.erickmurakami.openfinance.household.repository.HouseholdMemberRepository;
import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.dto.AppUserResponse;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.dto.SocialLoginResponse;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class HouseholdInvitationService {

    @Inject
    HouseholdInvitationRepository invitationRepository;

    @Inject
    HouseholdMemberRepository memberRepository;

    @Inject
    AppUserRepository userRepository;

    @Transactional
    public HouseholdInvitationResponse create(
            SocialIdentityRequest identity,
            UUID householdId,
            CreateHouseholdInvitationRequest request) {
        InviterContext inviter = requireHouseholdManager(identity, householdId);

        Household household = inviter.household();

        Instant now = Instant.now();

        String invitedEmail = request
                .invitedEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        ensureInvitedIsNotMember(household, invitedEmail);
        validateInvitation(inviter.inviter(), invitedEmail, household);

        String token = generateToken();
        String tokenHash = hashToken(token);

        HouseholdInvitation invitation = new HouseholdInvitation(
                household,
                invitedEmail,
                tokenHash,
                inviter.inviter(),
                now,
                now.plus(5, ChronoUnit.HOURS));
        invitationRepository.persist(invitation);
        return HouseholdInvitationResponse.fromDomain(invitation, token);
    }

    @Transactional
    public void revoke(SocialIdentityRequest identity, UUID invitationId) {
        HouseholdInvitation invitation = invitationRepository
                .findByIdOptional(invitationId)
                .orElseThrow(() -> new NotFoundException("Invitation not found"));
        InviterContext revoker = requireHouseholdManager(identity, invitation.getHousehold().getId());

        if (!invitation
                .getHousehold()
                .getId()
                .equals(revoker.household().getId())) {
            throw new NotFoundException("Invitation not found");
        }

        if (invitation.getStatus() != HouseholdInvitationStatus.PENDING) {
            throw new ClientErrorException("Invitation is not pending", 409);
        }

        invitation.revoke(revoker.inviter(), Instant.now());
        invitationRepository.flush();
    }

    @Transactional
    public void reject(SocialIdentityRequest invited, String token) {
        HouseholdInvitation invitation = requireInvitationForInvitee(
                invited,
                token);
        if (invitation.getStatus() == HouseholdInvitationStatus.REJECTED) {
            return;
        }
        Instant now = Instant.now();
        validatePendingInvitation(invitation, now);
        invitation.reject(now);
        invitationRepository.flush();
    }

    @Transactional
    public SocialLoginResponse accept(
            SocialIdentityRequest invited,
            String token) {
        HouseholdInvitation invitation = requireInvitationForInvitee(
                invited,
                token);
        Instant now = Instant.now();
        validatePendingInvitation(invitation, now);
        Optional<AppUser> userOptional = userRepository.findByGoogleSubject(
                invited.sub());
        AppUser user;
        boolean created;
        if (userOptional.isEmpty()) {
            String username = invited.name() == null ||
                    invited.name().isBlank()
                            ? "User"
                            : invited.name().trim();
            user = new AppUser(
                    invited.sub(),
                    invited.email().trim().toLowerCase(Locale.ROOT),
                    username,
                    UserStatus.ACTIVE);
            userRepository.persistAndFlush(user);
            created = true;
        } else {
            user = userOptional.get();
            created = false;
            if (user.getStatus() != UserStatus.ACTIVE) {
                throw new ForbiddenException("User is not active");
            }
            if (memberRepository.findActiveByUserId(user.getId()).isPresent()) {
                throw new ClientErrorException(
                        "User is already a member of this household",
                        409);
            }
        }
        HouseholdMember membership = new HouseholdMember(
                invitation.getHousehold(),
                user,
                HouseholdRole.MEMBER,
                HouseholdMemberStatus.ACTIVE);
        memberRepository.persist(membership);
        invitation.accept(user, now);
        invitationRepository.flush();
        return new SocialLoginResponse(
                AppUserResponse.fromDomain(user),
                HouseholdResponse.fromDomain(invitation.getHousehold()),
                created);
    }

    public List<HouseholdInvitationResponse> list(SocialIdentityRequest identity, UUID householdId) {
        requireHouseholdManager(identity, householdId);
        return invitationRepository.listFromHouseholdId(householdId)
                .stream()
                .map(HouseholdInvitationResponse::fromDomain)
                .toList();
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        if (token == null || token.isBlank()) {
            throw new BadRequestException("Token is required");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(
                    token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    private InviterContext requireHouseholdManager(SocialIdentityRequest identity, UUID householdId) {
        requireSocialIdentity(identity);
        AppUser user = userRepository.findByEmail(identity.email().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new NotFoundException("Household not found"));
        HouseholdMember member = memberRepository.findActiveByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException("Household not found"));
        if (member.getRole() == HouseholdRole.MEMBER) {
            throw new ForbiddenException("Only owners or admins can manage invitations");
        }
        return new InviterContext(user, member);
    }

    private HouseholdInvitation requireInvitationForInvitee(
            SocialIdentityRequest identity,
            String token) {
        String tokenHash = hashToken(token);
        HouseholdInvitation invitation = invitationRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new NotFoundException("Invitation not found"));

        requireSocialIdentity(identity);
        String invitedEmail = identity.email().trim().toLowerCase(Locale.ROOT);
        if (!invitation.getInvitedEmail().equals(invitedEmail)) {
            throw new NotFoundException("Invitation not found");
        }
        return invitation;
    }

    private void ensureInvitedIsNotMember(
            Household household,
            String invitedEmail) {
        Optional<AppUser> userOptional = userRepository.findByEmail(
                invitedEmail);
        if (userOptional.isPresent()) {
            AppUser user = userOptional.get();
            if (memberRepository.findActiveByUserId(user.getId()).isPresent()) {
                throw new BadRequestException("User is already a member");
            }
        }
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

    private void validateInvitation(
            AppUser inviter,
            String invitedEmail,
            Household household) {
        Optional<HouseholdInvitation> invitationOptional = invitationRepository.findPendingByHouseholdIdAndInvitedEmail(
                household.getId(),
                invitedEmail);
        if (invitationOptional.isPresent()) {
            HouseholdInvitation invitation = invitationOptional.get();
            Instant now = Instant.now();
            if (invitation.getExpiresAt().isAfter(now)) {
                throw new ClientErrorException(
                        "A pending invitation already exists for this email, revoke it to generate another",
                        409);
            }
            invitation.revoke(inviter, now);
            invitationRepository.flush();
        }
    }

    private void validatePendingInvitation(
            HouseholdInvitation invitation,
            Instant now) {
        if (invitation.getStatus() != HouseholdInvitationStatus.PENDING) {
            throw new ClientErrorException("Invitation is not pending", 409);
        }

        if (!invitation.getExpiresAt().isAfter(now)) {
            throw new ClientErrorException("Invitation is expired", 409);
        }
    }

    private record InviterContext(AppUser inviter, HouseholdMember membership) {
        public Household household() {
            return membership.getHousehold();
        }
    }
}
