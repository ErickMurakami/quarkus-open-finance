package dev.erickmurakami.openfinance.household.repository;

import dev.erickmurakami.openfinance.household.domain.Household;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HouseholdRepository implements PanacheRepository<Household>{

    public boolean existsAnyHousehold(){
        return count() > 0;
    }

    public void lockBootstrap(){
        getEntityManager().createNativeQuery("""
            SELECT pg_advisory_xact_lock(hashtext('open-finance-household-bootstrap'))
            """, String.class).getSingleResult();
    }
}
