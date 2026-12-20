package com.sanatan.routex.routing;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.dto.RoutingDecision;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class WeightedRoutingStrategy implements RoutingStrategy {

    @Override
    public RoutingStrategyType type() {
        return RoutingStrategyType.WEIGHTED;
    }

    @Override
    public RoutingDecision rank(List<PaymentProvider> candidates) {
        if (candidates.isEmpty()) {
            return new RoutingDecision(List.of(), "No eligible providers");
        }
        int totalWeight = candidates.stream().mapToInt(PaymentProvider::getWeight).sum();
        if (totalWeight <= 0) {
            return new RoutingDecision(candidates, "Fallback equal weights");
        }

        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        int cumulative = 0;
        PaymentProvider chosen = candidates.get(0);
        for (PaymentProvider p : candidates) {
            cumulative += p.getWeight();
            if (roll < cumulative) {
                chosen = p;
                break;
            }
        }

        List<PaymentProvider> ranked = new ArrayList<>();
        ranked.add(chosen);
        final PaymentProvider primary = chosen;
        candidates.stream()
                .filter(p -> !p.getCode().equals(primary.getCode()))
                .sorted(Comparator.comparingInt(PaymentProvider::getWeight).reversed())
                .forEach(ranked::add);

        return new RoutingDecision(ranked, "Weighted selection favored " + chosen.getCode());
    }
}
