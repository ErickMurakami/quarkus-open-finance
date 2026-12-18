package dev.erickmurakami.openfinance.transaction.repository;

import dev.erickmurakami.openfinance.transaction.domain.InstallmentPlan;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class InstallmentPlanRepository implements PanacheRepository<InstallmentPlan>{

}
