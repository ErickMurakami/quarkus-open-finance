package dev.erickmurakami.openfinance.household.repository;

import java.util.Optional;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import dev.erickmurakami.openfinance.household.domain.HouseholdMemberStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HouseholdMemberRepository implements PanacheRepository<HouseholdMember>{

    public Optional<HouseholdMember> findActiveByUserId(UUID userId){
        return find("user.id = ?1 and status = ?2", userId, HouseholdMemberStatus.ACTIVE).firstResultOptional();
    }
}
