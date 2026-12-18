package dev.erickmurakami.openfinance.household.repository;

import dev.erickmurakami.openfinance.household.domain.Household;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HouseholdRepository implements PanacheRepository<Household>{

}
