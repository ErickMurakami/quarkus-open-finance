package dev.erickmurakami.openfinance.household.repository;

import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.Household;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HouseholdRepository implements PanacheRepositoryBase<Household, UUID>{

    public boolean existsAnyHousehold(){
        return count() > 0;
    }

    public void lockBootstrap(){
        getEntityManager().createNativeQuery("""
            SELECT pg_advisory_xact_lock(hashtext('open-finance-household-bootstrap'))
            """, String.class).getSingleResult();
    }
}
