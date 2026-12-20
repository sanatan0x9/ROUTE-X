package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.dto.RoutingDecision;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RoundRobinRoutingStrategy implements RoutingStrategy {

    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public RoutingStrategyType type() {
        return RoutingStrategyType.ROUND_ROBIN;
    }

    @Override
    public RoutingDecision rank(List<PaymentProvider> candidates) {
        if (candidates.isEmpty()) {
            return new RoutingDecision(List.of(), "No eligible providers");
        }
        int start = Math.floorMod(counter.getAndIncrement(), candidates.size());
        List<PaymentProvider> ordered = new ArrayList<>(candidates.size());
        for (int i = 0; i < candidates.size(); i++) {
            ordered.add(candidates.get((start + i) % candidates.size()));
        }
        return new RoutingDecision(ordered, "Round-robin index " + start);
    }
}
