package com.sanatan.routex.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RegisterProviderRequest(
        @NotBlank String code,
        @NotBlank String displayName,
        @NotBlank String endpointUrl,
        @Min(0) int weight,
        @Min(1) int baseLatencyMs,
        @DecimalMin("0.0") @DecimalMax("1.0") double simulatedSuccessRate
) {}
