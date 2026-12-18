package dev.erickmurakami.openfinance.household.repository;

import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HouseholdMemberRepository implements PanacheRepository<HouseholdMember>{

}
