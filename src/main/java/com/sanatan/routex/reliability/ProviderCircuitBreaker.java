package com.sanatan.routex.reliability;

import com.sanatan.routex.domain.enums.CircuitState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe per-provider Circuit Breaker supporting CLOSED, OPEN, and HALF_OPEN states.
 */
@Component
public class ProviderCircuitBreaker {

    private final int failureThreshold;
    private final long openDurationSeconds;
    private final int halfOpenSuccessThreshold;
    private final ConcurrentHashMap<String, BreakerState> breakers = new ConcurrentHashMap<>();

    public ProviderCircuitBreaker(
            @Value("${routex.circuit-breaker.failure-threshold:5}") int failureThreshold,
            @Value("${routex.circuit-breaker.open-duration-seconds:15}") long openDurationSeconds,
            @Value("${routex.circuit-breaker.half-open-success-threshold:2}") int halfOpenSuccessThreshold) {
        this.failureThreshold = failureThreshold;
        this.openDurationSeconds = openDurationSeconds;
        this.halfOpenSuccessThreshold = halfOpenSuccessThreshold;
    }

    public boolean allowRequest(String providerCode) {
        BreakerState s = breakers.computeIfAbsent(providerCode, k -> new BreakerState());
        synchronized (s) {
            if (s.state == CircuitState.CLOSED) {
                return true;
            }
            if (s.state == CircuitState.OPEN) {
                if (Instant.now().isAfter(s.openedAt.plusSeconds(openDurationSeconds))) {
                    s.state = CircuitState.HALF_OPEN;
                    s.halfOpenSuccesses.set(0);
                    return true;
                }
                return false;
            }
            return true;
        }
    }

    public void recordSuccess(String providerCode) {
        BreakerState s = breakers.computeIfAbsent(providerCode, k -> new BreakerState());
        synchronized (s) {
            if (s.state == CircuitState.HALF_OPEN) {
                if (s.halfOpenSuccesses.incrementAndGet() >= halfOpenSuccessThreshold) {
                    s.state = CircuitState.CLOSED;
                    s.consecutiveFailures.set(0);
                }
            } else {
                s.consecutiveFailures.set(0);
            }
        }
    }

    public void recordFailure(String providerCode) {
        BreakerState s = breakers.computeIfAbsent(providerCode, k -> new BreakerState());
        synchronized (s) {
            if (s.state == CircuitState.HALF_OPEN) {
                s.state = CircuitState.OPEN;
                s.openedAt = Instant.now();
                return;
            }
            if (s.consecutiveFailures.incrementAndGet() >= failureThreshold) {
                s.state = CircuitState.OPEN;
                s.openedAt = Instant.now();
            }
        }
    }

    public CircuitState getState(String providerCode) {
        BreakerState s = breakers.get(providerCode);
        return s == null ? CircuitState.CLOSED : s.state;
    }

    private static final class BreakerState {
        volatile CircuitState state = CircuitState.CLOSED;
        final AtomicInteger consecutiveFailures = new AtomicInteger(0);
        final AtomicInteger halfOpenSuccesses = new AtomicInteger(0);
        volatile Instant openedAt = Instant.EPOCH;
    }
}
