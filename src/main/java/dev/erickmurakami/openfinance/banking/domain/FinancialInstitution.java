package dev.erickmurakami.openfinance.banking.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "financial_institutions")
public class FinancialInstitution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private String providerConnectorId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String logoUrl;

    @Column(nullable = false)
    private String countryCode;

    protected FinancialInstitution() {
    }

    public FinancialInstitution(String provider, String providerConnectorId, String name, String logoUrl, String countryCode) {
        this.provider = provider;
        this.providerConnectorId = providerConnectorId;
        this.name = name;
        this.logoUrl = logoUrl;
        this.countryCode = countryCode;
    }
}
