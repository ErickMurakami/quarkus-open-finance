package dev.erickmurakami.openfinance.household.domain;

import java.time.Instant;
import java.util.UUID;

import dev.erickmurakami.openfinance.identity.domain.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "household_invitations")
public class HouseholdInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @Column(name = "invited_email", nullable = false, length = 254)
    private String invitedEmail;

    @Column(name = "token_hash", nullable = false, length = 64, unique = true)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HouseholdInvitationStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invited_by_user_id", nullable = false)
    private AppUser invitedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "accepted_at", nullable = true)
    private Instant acceptedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "accepted_by_user_id", nullable = true)
    private AppUser acceptedBy;

    @Column(name = "revoked_at", nullable = true)
    private Instant revokedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "revoked_by_user_id", nullable = true)
    private AppUser revokedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "rejected_at", nullable = true)
    private Instant rejectedAt;

    protected HouseholdInvitation() {
    }

    public HouseholdInvitation(
            Household household,
            String invitedEmail,
            String tokenHash,
            AppUser invitedBy,
            Instant createdAt,
            Instant expiresAt) {
        this.household = household;
        this.invitedEmail = invitedEmail;
        this.tokenHash = tokenHash;
        this.invitedBy = invitedBy;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = HouseholdInvitationStatus.PENDING;
        this.updatedAt = createdAt;
    }

    public void revoke(AppUser user, Instant now) {
        this.revokedBy = user;
        this.revokedAt = now;
        this.status = HouseholdInvitationStatus.REVOKED;
        this.updatedAt = now;
    }

    public void reject(Instant now) {
        this.rejectedAt = now;
        this.status = HouseholdInvitationStatus.REJECTED;
        this.updatedAt = now;
    }

    public void accept(AppUser user, Instant now) {
        this.acceptedBy = user;
        this.acceptedAt = now;
        this.status = HouseholdInvitationStatus.ACCEPTED;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public Household getHousehold() {
        return household;
    }

    public String getInvitedEmail() {
        return invitedEmail;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public HouseholdInvitationStatus getStatus() {
        return status;
    }

    public AppUser getInvitedBy() {
        return invitedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public AppUser getAcceptedBy() {
        return acceptedBy;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public AppUser getRevokedBy() {
        return revokedBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getRejectedAt() {
        return rejectedAt;
    }
}
