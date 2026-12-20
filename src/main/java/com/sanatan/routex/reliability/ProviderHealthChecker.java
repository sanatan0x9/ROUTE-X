package com.sanatan.routex.reliability;

import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.enums.CircuitState;
import com.sanatan.routex.domain.enums.HealthStatus;
import com.sanatan.routex.repository.PaymentProviderRepository;
import com.sanatan.routex.routing.ProviderMetricsTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProviderHealthChecker {

    private static final Logger log = LoggerFactory.getLogger(ProviderHealthChecker.class);

    private final PaymentProviderRepository providerRepository;
    private final ProviderCircuitBreaker circuitBreaker;
    private final ProviderMetricsTracker metricsTracker;

    public ProviderHealthChecker(PaymentProviderRepository providerRepository,
                                 ProviderCircuitBreaker circuitBreaker,
                                 ProviderMetricsTracker metricsTracker) {
        this.providerRepository = providerRepository;
        this.circuitBreaker = circuitBreaker;
        this.metricsTracker = metricsTracker;
    }

    @Scheduled(fixedDelayString = "${routex.health-check.fixed-delay-ms:10000}")
    public void probeProviders() {
        List<PaymentProvider> providers = providerRepository.findByEnabledTrue();
        for (PaymentProvider p : providers) {
            CircuitState state = circuitBreaker.getState(p.getCode());
            double successRate = metricsTracker.getSuccessRate(p.getCode(), p.getSimulatedSuccessRate());

            HealthStatus nextStatus;
            if (state == CircuitState.OPEN) {
                nextStatus = HealthStatus.DOWN;
            } else if (state == CircuitState.HALF_OPEN || successRate < 0.90) {
                nextStatus = HealthStatus.DEGRADED;
            } else {
                nextStatus = HealthStatus.UP;
            }

            if (nextStatus != p.getHealthStatus()) {
                log.info("Provider {} health changed {} -> {}", p.getCode(), p.getHealthStatus(), nextStatus);
                p.updateHealthStatus(nextStatus);
                providerRepository.save(p);
            }
        }
    }
}
