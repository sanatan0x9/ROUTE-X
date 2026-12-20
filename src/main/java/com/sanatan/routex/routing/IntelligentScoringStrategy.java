package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.dto.RoutingDecision;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Computes a composite routing score from:
 * - rolling success rate (default weight 0.50)
 * - normalized inverse latency (default weight 0.30)
 * - configured traffic weight (default weight 0.20)
 */
@Component
public class IntelligentScoringStrategy implements RoutingStrategy {

    private final ProviderMetricsTracker metricsTracker;
    private final double successRateWeight;
    private final double latencyWeight;
    private final double configuredWeight;

    public IntelligentScoringStrategy(
            ProviderMetricsTracker metricsTracker,
            @Value("${routex.scoring.success-rate-weight:0.50}") double successRateWeight,
            @Value("${routex.scoring.latency-weight:0.30}") double latencyWeight,
            @Value("${routex.scoring.configured-weight:0.20}") double configuredWeight) {
        this.metricsTracker = metricsTracker;
        this.successRateWeight = successRateWeight;
        this.latencyWeight = latencyWeight;
        this.configuredWeight = configuredWeight;
    }

    @Override
    public RoutingStrategyType type() {
        return RoutingStrategyType.INTELLIGENT;
    }

    @Override
    public RoutingDecision rank(List<PaymentProvider> candidates) {
        if (candidates.isEmpty()) {
            return new RoutingDecision(List.of(), "No eligible providers");
        }
        int maxWeight = Math.max(1, candidates.stream().mapToInt(PaymentProvider::getWeight).max().orElse(1));
        double maxLatency = Math.max(1.0, candidates.stream()
                .mapToDouble(p -> metricsTracker.getEwmaLatencyMs(p.getCode(), p.getBaseLatencyMs()))
                .max().orElse(100.0));

        List<PaymentProvider> ranked = candidates.stream()
                .sorted(Comparator.comparingDouble(
                        (PaymentProvider p) -> score(p, maxWeight, maxLatency)).reversed())
                .toList();

        PaymentProvider top = ranked.get(0);
        return new RoutingDecision(ranked,
                String.format("Intelligent score selected %s (top composite score %.3f)",
                        top.getCode(), score(top, maxWeight, maxLatency)));
    }

    public double score(PaymentProvider provider, int maxWeight, double maxLatency) {
        double successRate = metricsTracker.getSuccessRate(
                provider.getCode(), provider.getSimulatedSuccessRate());
        double latency = metricsTracker.getEwmaLatencyMs(
                provider.getCode(), provider.getBaseLatencyMs());

        double latencyScore = 1.0 - Math.min(1.0, latency / maxLatency);
        double weightScore = (double) provider.getWeight() / maxWeight;

        return (successRate * successRateWeight)
                + (latencyScore * latencyWeight)
                + (weightScore * configuredWeight);
    }
}
