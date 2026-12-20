package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.dto.RoutingDecision;

import java.util.List;

public interface RoutingStrategy {
    RoutingStrategyType type();
    RoutingDecision rank(List<PaymentProvider> candidates);
}
