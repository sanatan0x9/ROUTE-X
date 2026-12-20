package com.sanatan.routex.domain.entity;

import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.domain.enums.TransactionStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "routing_transactions")
public class RoutingTransaction {

    @Id
    private UUID id;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 128)
    private String idempotencyKey;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "strategy_used", nullable = false, length = 30)
    private RoutingStrategyType strategyUsed;

    @Column(name = "selected_provider_code", length = 40)
    private String selectedProviderCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;

    @Column(name = "total_attempts", nullable = false)
    private int totalAttempts;

    @Column(name = "routing_overhead_ms", nullable = false)
    private double routingOverheadMs;

    @Column(name = "provider_reference", length = 120)
    private String providerReference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected RoutingTransaction() {}

    public RoutingTransaction(String idempotencyKey, BigDecimal amount, String currency,
                              String paymentMethod, RoutingStrategyType strategyUsed) {
        this.id = UUID.randomUUID();
        this.idempotencyKey = idempotencyKey;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.strategyUsed = strategyUsed;
        this.status = TransactionStatus.PENDING;
        this.totalAttempts = 0;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void completeSuccess(String providerCode, String providerRef, int attempts, double overheadMs) {
        this.selectedProviderCode = providerCode;
        this.providerReference = providerRef;
        this.totalAttempts = attempts;
        this.routingOverheadMs = overheadMs;
        this.status = TransactionStatus.SUCCEEDED;
        this.updatedAt = Instant.now();
    }

    public void completeFailure(int attempts, double overheadMs) {
        this.totalAttempts = attempts;
        this.routingOverheadMs = overheadMs;
        this.status = TransactionStatus.FAILED;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getPaymentMethod() { return paymentMethod; }
    public RoutingStrategyType getStrategyUsed() { return strategyUsed; }
    public String getSelectedProviderCode() { return selectedProviderCode; }
    public TransactionStatus getStatus() { return status; }
    public int getTotalAttempts() { return totalAttempts; }
    public double getRoutingOverheadMs() { return routingOverheadMs; }
    public String getProviderReference() { return providerReference; }
    public Instant getCreatedAt() { return createdAt; }
}
