package com.sanatan.routex.service;

import com.sanatan.routex.domain.entity.PaymentProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulated upstream payment gateway executor reflecting each provider's
 * configured latency profile and success probability.
 */
@Component
public class ProviderGatewayClient {

    public ExecutionResult execute(PaymentProvider provider, BigDecimal amount, String paymentMethod) {
        long startNanos = System.nanoTime();
        double roll = ThreadLocalRandom.current().nextDouble();
        boolean success = roll <= provider.getSimulatedSuccessRate();
        long latencyMs = (System.nanoTime() - startNanos) / 1_000_000L + Math.max(1L, provider.getBaseLatencyMs() / 10L);

        if (success) {
            String ref = provider.getCode() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            return new ExecutionResult(true, ref, latencyMs, null);
        }
        return new ExecutionResult(false, null, latencyMs, "Simulated transient PSP failure on " + provider.getCode());
    }

    public record ExecutionResult(boolean success, String reference, long latencyMs, String errorMessage) {}
}
