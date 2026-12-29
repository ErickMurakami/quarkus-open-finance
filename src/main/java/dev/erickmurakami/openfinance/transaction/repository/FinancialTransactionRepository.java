package dev.erickmurakami.openfinance.transaction.repository;

import java.util.UUID;

import dev.erickmurakami.openfinance.transaction.domain.FinancialTransaction;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FinancialTransactionRepository implements PanacheRepositoryBase<FinancialTransaction, UUID> {

}
