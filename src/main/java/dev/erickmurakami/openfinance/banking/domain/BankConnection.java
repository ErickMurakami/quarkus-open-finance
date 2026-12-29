package dev.erickmurakami.openfinance.banking.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class BankConnection {

    @Column(name = "provider", nullable = false)
    private String provider;

    @Column(name = "external_item_id")
    private String externalItemId;

    @Enumerated(EnumType.STRING)
    private ConnectionStatus status;

    @Column(name = "consent_expires_at")
    private Instant consentExpiresAt;

    @Column(name = "last_successful_sync_at")
    private Instant lastSyncedAt;

    protected BankConnection() {
    }

    public BankConnection(String provider, String externalItemId, ConnectionStatus status, Instant consentExpiresAt,
            Instant lastSyncedAt) {
        this.provider = provider;
        this.externalItemId = externalItemId;
        this.status = status;
        this.consentExpiresAt = consentExpiresAt;
        this.lastSyncedAt = lastSyncedAt;
    }
}
