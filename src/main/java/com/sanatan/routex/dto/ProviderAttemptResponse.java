package com.sanatan.routex.dto;

import com.sanatan.routex.domain.entity.ProviderAttempt;

import java.time.Instant;
import java.util.UUID;

public record ProviderAttemptResponse(
        UUID id,
        String providerCode,
        int attemptNumber,
        boolean success,
        long latencyMs,
        String errorMessage,
        Instant createdAt
) {
    public static ProviderAttemptResponse from(ProviderAttempt a) {
        return new ProviderAttemptResponse(
                a.getId(),
                a.getProviderCode(),
                a.getAttemptNumber(),
                a.isSuccess(),
                a.getLatencyMs(),
                a.getErrorMessage(),
                a.getCreatedAt()
        );
    }
}
