
package dev.erickmurakami.openfinance.transaction.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import dev.erickmurakami.openfinance.banking.domain.FinancialAccount;
import jakarta.persistence.*;

@Entity
@Table(
    name = "financial_transactions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_transaction_account_provider_id",
            columnNames = {"financial_account_id", "provider_transaction_id"}
        )
    }
)
public class FinancialTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "financial_account_id", nullable = false)
    private FinancialAccount financialAccount;

    @Column(name = "provider_transaction_id", nullable = false)
    private String providerTransactionId;

    @Column(nullable = false)
    private String description;

    @Column(name = "merchant_name")
    private String merchantName;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;

    @Column(name = "posted_at", nullable = false)
    private Instant postedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "installment_plan_id")
    private InstallmentPlan installmentPlan;

    @Column(name = "installment_number")
    private Integer installmentNumber;

    protected FinancialTransaction() {
    }
}
