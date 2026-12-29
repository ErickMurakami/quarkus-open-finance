package dev.erickmurakami.openfinance.household.domain;

import java.time.LocalDateTime;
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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "household_members", uniqueConstraints = {
        @UniqueConstraint(name = "uk_household_member_user", columnNames = { "household_id", "user_id" })
})
public class HouseholdMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HouseholdRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HouseholdMemberStatus status;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    protected HouseholdMember() {
    }

    public HouseholdMember(Household household, AppUser user, HouseholdRole role, HouseholdMemberStatus status) {
        this.household = household;
        this.user = user;
        this.role = role;
        this.status = status;
        this.joinedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public Household getHousehold() {
        return household;
    }

    public AppUser getUser() {
        return user;
    }

    public HouseholdRole getRole() {
        return role;
    }

    public HouseholdMemberStatus getStatus() {
        return status;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
