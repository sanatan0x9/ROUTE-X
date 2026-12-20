package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.dto.RoutingDecision;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IntelligentScoringStrategyTest {

    @Test
    void ranksHigherSuccessRateAndLowerLatencyFirst() {
        ProviderMetricsTracker tracker = new ProviderMetricsTracker();
        IntelligentScoringStrategy strategy = new IntelligentScoringStrategy(tracker, 0.50, 0.30, 0.20);

        PaymentProvider fastReliable = new PaymentProvider("RAZORPAY", "Razorpay", "https://r", 50, 30, 0.99);
        PaymentProvider slowFlaky = new PaymentProvider("LEGACY", "Legacy", "https://l", 10, 200, 0.70);

        tracker.recordSuccess("RAZORPAY", 25);
        tracker.recordFailure("LEGACY", 250);

        RoutingDecision decision = strategy.rank(List.of(slowFlaky, fastReliable));
        assertEquals("RAZORPAY", decision.rankedProviders().get(0).getCode());
    }
}
