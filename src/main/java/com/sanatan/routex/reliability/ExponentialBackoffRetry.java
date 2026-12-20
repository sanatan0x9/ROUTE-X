package com.sanatan.routex.reliability;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class ExponentialBackoffRetry {

    private final int maxAttempts;
    private final long initialBackoffMs;
    private final double multiplier;
    private final long maxBackoffMs;

    public ExponentialBackoffRetry(
            @Value("${routex.retry.max-attempts:2}") int maxAttempts,
            @Value("${routex.retry.initial-backoff-ms:50}") long initialBackoffMs,
            @Value("${routex.retry.multiplier:2.0}") double multiplier,
            @Value("${routex.retry.max-backoff-ms:500}") long maxBackoffMs) {
        this.maxAttempts = maxAttempts;
        this.initialBackoffMs = initialBackoffMs;
        this.multiplier = multiplier;
        this.maxBackoffMs = maxBackoffMs;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long computeBackoffMs(int attemptNumber) {
        double raw = initialBackoffMs * Math.pow(multiplier, Math.max(0, attemptNumber - 1));
        long capped = Math.min(maxBackoffMs, (long) raw);
        long jitter = ThreadLocalRandom.current().nextLong(0, Math.max(1L, capped / 4));
        return Math.min(maxBackoffMs, capped + jitter);
    }

    public void sleepBackoff(int attemptNumber) {
        long ms = computeBackoffMs(attemptNumber);
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
