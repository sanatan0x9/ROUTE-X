package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoundRobinRoutingStrategyTest {

    @Test
    void rotatesAcrossCandidatesDeterministically() {
        RoundRobinRoutingStrategy strategy = new RoundRobinRoutingStrategy();
        PaymentProvider a = new PaymentProvider("A", "A", "https://a", 10, 40, 0.99);
        PaymentProvider b = new PaymentProvider("B", "B", "https://b", 10, 40, 0.99);

        assertEquals("A", strategy.rank(List.of(a, b)).rankedProviders().get(0).getCode());
        assertEquals("B", strategy.rank(List.of(a, b)).rankedProviders().get(0).getCode());
        assertEquals("A", strategy.rank(List.of(a, b)).rankedProviders().get(0).getCode());
    }
}
