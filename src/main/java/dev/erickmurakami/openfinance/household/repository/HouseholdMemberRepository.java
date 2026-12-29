package dev.erickmurakami.openfinance.household.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdMemberStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HouseholdMemberRepository implements PanacheRepositoryBase<HouseholdMember, UUID> {

    public Optional<HouseholdMember> findActiveByUserId(UUID userId) {
        return find("user.id = ?1 and status = ?2", userId, HouseholdMemberStatus.ACTIVE).firstResultOptional();
    }

    public Optional<HouseholdMember> findActiveByUserIdAndHouseholdId(UUID userId, UUID householdId) {
        return find("user.id = ?1 and household.id = ?3 and status = ?2", userId, householdId,
                HouseholdMemberStatus.ACTIVE)
                .firstResultOptional();
    }

    public List<HouseholdMember> listHouseholdMembers(UUID householdId) {
        return find("household.id", householdId).list();
    }

    public List<HouseholdMember> listActiveByUserId(UUID userId) {
        return find("user.id = ?1 and status = ?2", userId, HouseholdMemberStatus.ACTIVE).list();
    }

    public Optional<HouseholdMember> findActiveById(UUID id) {
        return find("id = ?1 and status = ?2", id, HouseholdMemberStatus.ACTIVE).firstResultOptional();
    }
}
