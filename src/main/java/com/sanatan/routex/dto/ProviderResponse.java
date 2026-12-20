package com.sanatan.routex.dto;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.enums.CircuitState;
import com.sanatan.routex.domain.enums.HealthStatus;

import java.util.UUID;

public record ProviderResponse(
        UUID id,
        String code,
        String displayName,
        int weight,
        HealthStatus healthStatus,
        CircuitState circuitState,
        double successRate,
        double ewmaLatencyMs,
        boolean enabled
) {
    public static ProviderResponse from(PaymentProvider p, CircuitState state,
                                        double successRate, double ewmaLatencyMs) {
        return new ProviderResponse(
                p.getId(),
                p.getCode(),
                p.getDisplayName(),
                p.getWeight(),
                p.getHealthStatus(),
                state,
                successRate,
                ewmaLatencyMs,
                p.isEnabled()
        );
    }
}
