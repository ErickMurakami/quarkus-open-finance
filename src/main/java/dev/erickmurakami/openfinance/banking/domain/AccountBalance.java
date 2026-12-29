package dev.erickmurakami.openfinance.banking.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "account_balances")
public class AccountBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "financial_account_id", nullable = false)
    private FinancialAccount financialAccount;

    @Column(name = "available_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal availableBalance;

    @Column(name = "current_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    protected AccountBalance() {
    }

    public AccountBalance(FinancialAccount financialAccount, BigDecimal availableBalance, BigDecimal currentBalance,
            Instant recordedAt) {
        this.financialAccount = financialAccount;
        this.availableBalance = availableBalance;
        this.currentBalance = currentBalance;
        this.recordedAt = recordedAt;
    }
}
