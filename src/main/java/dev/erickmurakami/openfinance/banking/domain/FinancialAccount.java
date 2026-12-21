package dev.erickmurakami.openfinance.banking.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdMember;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "financial_accounts")
public class FinancialAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_member_id", nullable = false)
    private HouseholdMember householdMember;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "financial_institution_id", nullable = false)
    private FinancialInstitution financialInstitution;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "provider_account_id", nullable = false, length = 255)
    private String providerAccountId;

    @Column(name = "masked_number", nullable = false, length = 120)
    private String maskedNumber;

    @Column(name = "current_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;

    @Embedded
    private BankConnection bankConnection;

    @Column(name = "balance_updated_at", nullable = false)
    private Instant balanceUpdatedAt;

    protected FinancialAccount() {
    }

    public FinancialAccount(HouseholdMember householdMember, FinancialInstitution financialInstitution, String name,
                            AccountType type, String currencyCode, String providerAccountId, String maskedNumber,
                            BigDecimal currentBalance, BankConnection bankConnection, Instant balanceUpdatedAt) {
        this.householdMember = householdMember;
        this.financialInstitution = financialInstitution;
        this.name = name;
        this.type = type;
        this.currencyCode = currencyCode;
        this.providerAccountId = providerAccountId;
        this.maskedNumber = maskedNumber;
        this.currentBalance = currentBalance;
        this.bankConnection = bankConnection;
        this.balanceUpdatedAt = balanceUpdatedAt;
    }
}
