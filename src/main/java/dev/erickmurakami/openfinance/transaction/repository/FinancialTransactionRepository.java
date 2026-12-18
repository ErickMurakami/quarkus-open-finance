package dev.erickmurakami.openfinance.transaction.repository;

import dev.erickmurakami.openfinance.transaction.domain.FinancialTransaction;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FinancialTransactionRepository implements PanacheRepository<FinancialTransaction>{

}
