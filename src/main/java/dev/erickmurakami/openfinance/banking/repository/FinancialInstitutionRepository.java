package dev.erickmurakami.openfinance.banking.repository;

import java.util.UUID;

import dev.erickmurakami.openfinance.banking.domain.FinancialInstitution;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FinancialInstitutionRepository implements PanacheRepositoryBase<FinancialInstitution, UUID> {

}
