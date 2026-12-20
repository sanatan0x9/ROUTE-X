package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.dto.RoutingDecision;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class LatencyBasedRoutingStrategy implements RoutingStrategy {

    private final ProviderMetricsTracker metricsTracker;

    public LatencyBasedRoutingStrategy(ProviderMetricsTracker metricsTracker) {
        this.metricsTracker = metricsTracker;
    }

    @Override
    public RoutingStrategyType type() {
        return RoutingStrategyType.LATENCY_BASED;
    }

    @Override
    public RoutingDecision rank(List<PaymentProvider> candidates) {
        List<PaymentProvider> ranked = candidates.stream()
                .sorted(Comparator.comparingDouble(
                        p -> metricsTracker.getEwmaLatencyMs(p.getCode(), p.getBaseLatencyMs())))
                .toList();
        String winner = ranked.isEmpty() ? "none" : ranked.get(0).getCode();
        return new RoutingDecision(ranked, "Lowest EWMA latency provider: " + winner);
    }
}
