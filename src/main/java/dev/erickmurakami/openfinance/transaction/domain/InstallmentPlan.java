package dev.erickmurakami.openfinance.transaction.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.Household;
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

@Entity
@Table(name = "installment_plans")
public class InstallmentPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal installmentAmount;

    @Column(nullable = false)
    private Integer totalInstallments;

    @Column(nullable = false)
    private LocalDate purchaseDate;

    @Column(nullable = false, length = 3)
    private String currencyCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InstallmentPlanStatus status;

    protected InstallmentPlan() {
    }

    public InstallmentPlan(Household household, String description,
                           BigDecimal totalAmount, BigDecimal installmentAmount, Integer totalInstallments,
                           LocalDate purchaseDate, String currencyCode, InstallmentPlanStatus status) {
        this.household = household;
        this.description = description;
        this.totalAmount = totalAmount;
        this.installmentAmount = installmentAmount;
        this.totalInstallments = totalInstallments;
        this.purchaseDate = purchaseDate;
        this.currencyCode = currencyCode;
        this.status = status;
    }
}
