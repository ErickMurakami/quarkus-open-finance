package dev.erickmurakami.openfinance.transaction.repository;

import java.util.UUID;

import dev.erickmurakami.openfinance.transaction.domain.InstallmentPlan;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class InstallmentPlanRepository implements PanacheRepositoryBase<InstallmentPlan, UUID> {

}
