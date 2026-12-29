package dev.erickmurakami.openfinance.transaction.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import dev.erickmurakami.openfinance.banking.domain.FinancialAccount;
import jakarta.persistence.Column;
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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "financial_transactions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_transaction_account_provider_id", columnNames = { "financial_account_id",
                "provider_transaction_id" })
})
public class FinancialTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "financial_account_id", nullable = false)
    private FinancialAccount financialAccount;

    @Column(name = "provider_transaction_id", nullable = false, length = 255)
    private String providerTransactionId;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "merchant_name", length = 255)
    private String merchantName;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionStatus status;

    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;

    @Column(name = "posted_at")
    private Instant postedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "installment_plan_id")
    private InstallmentPlan installmentPlan;

    @Column(name = "installment_number")
    private Integer installmentNumber;

    protected FinancialTransaction() {
    }

    public FinancialTransaction(
            FinancialAccount financialAccount,
            String providerTransactionId,
            String description,
            String merchantName,
            BigDecimal amount,
            String currencyCode,
            TransactionType type,
            TransactionStatus status,
            Instant transactionDate,
            Instant postedAt,
            InstallmentPlan installmentPlan,
            Integer installmentNumber) {
        this.financialAccount = financialAccount;
        this.providerTransactionId = providerTransactionId;
        this.description = description;
        this.merchantName = merchantName;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.type = type;
        this.status = status;
        this.transactionDate = transactionDate;
        this.postedAt = postedAt;
        this.installmentPlan = installmentPlan;
        this.installmentNumber = installmentNumber;
    }

    public UUID getId() {
        return id;
    }

    public FinancialAccount getFinancialAccount() {
        return financialAccount;
    }

    public String getProviderTransactionId() {
        return providerTransactionId;
    }

    public String getDescription() {
        return description;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public Instant getTransactionDate() {
        return transactionDate;
    }

    public Instant getPostedAt() {
        return postedAt;
    }

    public InstallmentPlan getInstallmentPlan() {
        return installmentPlan;
    }

    public Integer getInstallmentNumber() {
        return installmentNumber;
    }
}
