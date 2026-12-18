package dev.erickmurakami.openfinance.banking.repository;

import dev.erickmurakami.openfinance.banking.domain.BankConnection;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BankConnectionRepository implements PanacheRepository<BankConnection> {

}
