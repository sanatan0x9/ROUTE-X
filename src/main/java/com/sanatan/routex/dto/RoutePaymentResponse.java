package com.sanatan.routex.dto;

import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.domain.enums.TransactionStatus;

import java.util.UUID;

public record RoutePaymentResponse(
        UUID transactionId,
        TransactionStatus status,
        RoutingStrategyType strategyUsed,
        String selectedProvider,
        String providerReference,
        int totalAttempts,
        double routingOverheadMs,
        String decisionReason
) {}
