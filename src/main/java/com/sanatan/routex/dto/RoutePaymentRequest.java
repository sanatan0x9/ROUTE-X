package com.sanatan.routex.dto;

import com.sanatan.routex.domain.enums.RoutingStrategyType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RoutePaymentRequest(
        @NotNull @DecimalMin("1.00") BigDecimal amount,
        @NotBlank String currency,
        @NotBlank String paymentMethod,
        RoutingStrategyType strategy
) {
    public RoutingStrategyType effectiveStrategy() {
        return strategy != null ? strategy : RoutingStrategyType.INTELLIGENT;
    }
}
