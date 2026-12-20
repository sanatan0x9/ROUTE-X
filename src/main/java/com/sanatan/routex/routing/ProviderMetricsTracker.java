package com.sanatan.routex.routing;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * Lock-free in-memory sliding stats & EWMA latency tracker per payment provider.
 */
@Component
public class ProviderMetricsTracker {

    private static final double EWMA_ALPHA = 0.25;
    private final ConcurrentHashMap<String, ProviderStats> statsMap = new ConcurrentHashMap<>();

    public void recordSuccess(String providerCode, long latencyMs) {
        statsMap.computeIfAbsent(providerCode, k -> new ProviderStats(latencyMs))
                .record(true, latencyMs);
    }

    public void recordFailure(String providerCode, long latencyMs) {
        statsMap.computeIfAbsent(providerCode, k -> new ProviderStats(latencyMs))
                .record(false, latencyMs);
    }

    public double getSuccessRate(String providerCode, double defaultRate) {
        ProviderStats s = statsMap.get(providerCode);
        if (s == null || s.total.sum() == 0) {
            return defaultRate;
        }
        return (double) s.successes.sum() / s.total.sum();
    }

    public double getEwmaLatencyMs(String providerCode, double defaultLatencyMs) {
        ProviderStats s = statsMap.get(providerCode);
        if (s == null || s.total.sum() == 0) {
            return defaultLatencyMs;
        }
        return s.ewmaLatencyMs;
    }

    public long getTotalRequests(String providerCode) {
        ProviderStats s = statsMap.get(providerCode);
        return s == null ? 0L : s.total.sum();
    }

    private static final class ProviderStats {
        final LongAdder total = new LongAdder();
        final LongAdder successes = new LongAdder();
        volatile double ewmaLatencyMs;

        ProviderStats(double initialLatencyMs) {
            this.ewmaLatencyMs = initialLatencyMs;
        }

        void record(boolean ok, long latencyMs) {
            total.increment();
            if (ok) {
                successes.increment();
            }
            this.ewmaLatencyMs = (EWMA_ALPHA * latencyMs) + ((1.0 - EWMA_ALPHA) * this.ewmaLatencyMs);
        }
    }
}
