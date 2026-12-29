package dev.erickmurakami.openfinance.banking.repository;

import java.util.UUID;

import dev.erickmurakami.openfinance.banking.domain.AccountBalance;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AccountBalanceRepository implements PanacheRepositoryBase<AccountBalance, UUID> {

}
