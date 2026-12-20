package com.sanatan.routex.service;

import com.sanatan.routex.common.ApiError;
import com.sanatan.routex.common.Result;
import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.dto.ProviderResponse;
import com.sanatan.routex.dto.RegisterProviderRequest;
import com.sanatan.routex.dto.RoutingMetricsResponse;
import com.sanatan.routex.reliability.ProviderCircuitBreaker;
import com.sanatan.routex.repository.PaymentProviderRepository;
import com.sanatan.routex.routing.ProviderMetricsTracker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProviderRegistryService {

    private final PaymentProviderRepository providerRepository;
    private final ProviderCircuitBreaker circuitBreaker;
    private final ProviderMetricsTracker metricsTracker;

    public ProviderRegistryService(PaymentProviderRepository providerRepository,
                                   ProviderCircuitBreaker circuitBreaker,
                                   ProviderMetricsTracker metricsTracker) {
        this.providerRepository = providerRepository;
        this.circuitBreaker = circuitBreaker;
        this.metricsTracker = metricsTracker;
    }

    @Transactional(readOnly = true)
    public List<ProviderResponse> listAll() {
        return providerRepository.findAll().stream()
                .map(p -> ProviderResponse.from(
                        p,
                        circuitBreaker.getState(p.getCode()),
                        metricsTracker.getSuccessRate(p.getCode(), p.getSimulatedSuccessRate()),
                        metricsTracker.getEwmaLatencyMs(p.getCode(), p.getBaseLatencyMs())))
                .toList();
    }

    @Transactional
    public Result<ProviderResponse, ApiError> register(RegisterProviderRequest req) {
        if (providerRepository.findByCode(req.code().toUpperCase()).isPresent()) {
            return Result.err(ApiError.conflict("Provider already exists: " + req.code()));
        }
        PaymentProvider saved = providerRepository.save(new PaymentProvider(
                req.code(), req.displayName(), req.endpointUrl(),
                req.weight(), req.baseLatencyMs(), req.simulatedSuccessRate()));
        return Result.ok(ProviderResponse.from(
                saved, circuitBreaker.getState(saved.getCode()),
                saved.getSimulatedSuccessRate(), saved.getBaseLatencyMs()));
    }

    @Transactional
    public Result<ProviderResponse, ApiError> updateWeight(String code, int weight) {
        return providerRepository.findByCode(code.toUpperCase())
                .map(p -> {
                    p.updateWeight(weight);
                    providerRepository.save(p);
                    return Result.<ProviderResponse, ApiError>ok(ProviderResponse.from(
                            p,
                            circuitBreaker.getState(p.getCode()),
                            metricsTracker.getSuccessRate(p.getCode(), p.getSimulatedSuccessRate()),
                            metricsTracker.getEwmaLatencyMs(p.getCode(), p.getBaseLatencyMs())));
                })
                .orElseGet(() -> Result.err(ApiError.notFound("Provider not found: " + code)));
    }

    @Transactional(readOnly = true)
    public RoutingMetricsResponse snapshotMetrics() {
        List<RoutingMetricsResponse.ProviderMetricSnapshot> list = providerRepository.findAll().stream()
                .map(p -> new RoutingMetricsResponse.ProviderMetricSnapshot(
                        p.getCode(),
                        p.getHealthStatus(),
                        circuitBreaker.getState(p.getCode()),
                        p.getWeight(),
                        metricsTracker.getSuccessRate(p.getCode(), p.getSimulatedSuccessRate()),
                        metricsTracker.getEwmaLatencyMs(p.getCode(), p.getBaseLatencyMs()),
                        metricsTracker.getTotalRequests(p.getCode())))
                .toList();
        return new RoutingMetricsResponse(list);
    }
}
