package com.sanatan.routex.domain.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "provider_attempts")
public class ProviderAttempt {

    @Id
    private UUID id;

    @Column(name = "transaction_id", nullable = false)
    private UUID transactionId;

    @Column(name = "provider_code", nullable = false, length = 40)
    private String providerCode;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Column(nullable = false)
    private boolean success;

    @Column(name = "latency_ms", nullable = false)
    private long latencyMs;

    @Column(name = "error_message", length = 255)
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ProviderAttempt() {}

    public ProviderAttempt(UUID transactionId, String providerCode, int attemptNumber,
                           boolean success, long latencyMs, String errorMessage) {
        this.id = UUID.randomUUID();
        this.transactionId = transactionId;
        this.providerCode = providerCode;
        this.attemptNumber = attemptNumber;
        this.success = success;
        this.latencyMs = latencyMs;
        this.errorMessage = errorMessage;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getTransactionId() { return transactionId; }
    public String getProviderCode() { return providerCode; }
    public int getAttemptNumber() { return attemptNumber; }
    public boolean isSuccess() { return success; }
    public long getLatencyMs() { return latencyMs; }
    public String getErrorMessage() { return errorMessage; }
    public Instant getCreatedAt() { return createdAt; }
}
