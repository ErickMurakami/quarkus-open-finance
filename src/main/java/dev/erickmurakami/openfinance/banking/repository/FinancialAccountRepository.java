package dev.erickmurakami.openfinance.banking.repository;

import dev.erickmurakami.openfinance.banking.domain.FinancialAccount;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FinancialAccountRepository implements PanacheRepository<FinancialAccount>{

}
