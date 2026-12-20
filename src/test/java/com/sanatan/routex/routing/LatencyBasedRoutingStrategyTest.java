package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LatencyBasedRoutingStrategyTest {

    @Test
    void selectsLowestEwmaLatencyProvider() {
        ProviderMetricsTracker tracker = new ProviderMetricsTracker();
        LatencyBasedRoutingStrategy strategy = new LatencyBasedRoutingStrategy(tracker);

        PaymentProvider p1 = new PaymentProvider("P1", "P1", "https://p1", 10, 100, 0.98);
        PaymentProvider p2 = new PaymentProvider("P2", "P2", "https://p2", 10, 40, 0.98);

        tracker.recordSuccess("P1", 120);
        tracker.recordSuccess("P2", 20);

        assertEquals("P2", strategy.rank(List.of(p1, p2)).rankedProviders().get(0).getCode());
    }
}
