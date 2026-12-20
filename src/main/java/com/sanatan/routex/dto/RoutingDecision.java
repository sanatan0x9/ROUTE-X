package com.sanatan.routex.dto;

import com.sanatan.routex.domain.entity.PaymentProvider;

import java.util.List;

public record RoutingDecision(
        List<PaymentProvider> rankedProviders,
        String reason
) {}
