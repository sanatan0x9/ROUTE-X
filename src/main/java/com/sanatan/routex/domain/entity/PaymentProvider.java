package com.sanatan.routex.domain.entity;

import com.sanatan.routex.domain.enums.HealthStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_providers")
public class PaymentProvider {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "endpoint_url", nullable = false, length = 300)
    private String endpointUrl;

    @Column(nullable = false)
    private int weight;

    @Column(name = "base_latency_ms", nullable = false)
    private int baseLatencyMs;

    @Column(name = "simulated_success_rate", nullable = false)
    private double simulatedSuccessRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "health_status", nullable = false, length = 20)
    private HealthStatus healthStatus = HealthStatus.UP;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PaymentProvider() {}

    public PaymentProvider(String code, String displayName, String endpointUrl,
                           int weight, int baseLatencyMs, double simulatedSuccessRate) {
        this.id = UUID.randomUUID();
        this.code = code.toUpperCase();
        this.displayName = displayName;
        this.endpointUrl = endpointUrl;
        this.weight = weight;
        this.baseLatencyMs = baseLatencyMs;
        this.simulatedSuccessRate = simulatedSuccessRate;
        this.healthStatus = HealthStatus.UP;
        this.enabled = true;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void updateWeight(int newWeight) {
        this.weight = Math.max(0, newWeight);
        this.updatedAt = Instant.now();
    }

    public void updateHealthStatus(HealthStatus status) {
        this.healthStatus = status;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }
    public String getEndpointUrl() { return endpointUrl; }
    public int getWeight() { return weight; }
    public int getBaseLatencyMs() { return baseLatencyMs; }
    public double getSimulatedSuccessRate() { return simulatedSuccessRate; }
    public HealthStatus getHealthStatus() { return healthStatus; }
    public boolean isEnabled() { return enabled; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
