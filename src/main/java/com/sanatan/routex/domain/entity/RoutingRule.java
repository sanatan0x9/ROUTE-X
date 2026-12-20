package com.sanatan.routex.domain.entity;

import com.sanatan.routex.domain.enums.RoutingStrategyType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "routing_rules")
public class RoutingRule {

    @Id
    private UUID id;

    @Column(name = "rule_name", nullable = false, unique = true, length = 100)
    private String ruleName;

    @Column(name = "payment_method", length = 30)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RoutingStrategyType strategy;

    @Column(nullable = false)
    private int priority = 100;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RoutingRule() {}

    public UUID getId() { return id; }
    public String getRuleName() { return ruleName; }
    public String getPaymentMethod() { return paymentMethod; }
    public RoutingStrategyType getStrategy() { return strategy; }
    public int getPriority() { return priority; }
    public boolean isActive() { return active; }
}
