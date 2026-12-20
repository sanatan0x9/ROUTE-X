package com.sanatan.routex.dto;

import com.sanatan.routex.domain.enums.CircuitState;
import com.sanatan.routex.domain.enums.HealthStatus;

import java.util.List;

public record RoutingMetricsResponse(
        List<ProviderMetricSnapshot> providers
) {
    public record ProviderMetricSnapshot(
            String providerCode,
            HealthStatus healthStatus,
            CircuitState circuitState,
            int configuredWeight,
            double successRate,
            double ewmaLatencyMs,
            long totalRequests
    ) {}
}
