package com.sanatan.routex.service;

import com.sanatan.routex.common.ApiError;
import com.sanatan.routex.common.Result;
import com.sanatan.routex.domain.entity.PaymentProvider;
import com.sanatan.routex.domain.entity.ProviderAttempt;
import com.sanatan.routex.domain.entity.RoutingTransaction;
import com.sanatan.routex.domain.enums.RoutingStrategyType;
import com.sanatan.routex.dto.ProviderAttemptResponse;
import com.sanatan.routex.dto.RoutePaymentRequest;
import com.sanatan.routex.dto.RoutePaymentResponse;
import com.sanatan.routex.dto.RoutingDecision;
import com.sanatan.routex.reliability.ExponentialBackoffRetry;
import com.sanatan.routex.reliability.ProviderCircuitBreaker;
import com.sanatan.routex.repository.PaymentProviderRepository;
import com.sanatan.routex.repository.ProviderAttemptRepository;
import com.sanatan.routex.repository.RoutingTransactionRepository;
import com.sanatan.routex.routing.ProviderMetricsTracker;
import com.sanatan.routex.routing.RoutingStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RoutingOrchestratorService {

    private final PaymentProviderRepository providerRepository;
    private final RoutingTransactionRepository transactionRepository;
    private final ProviderAttemptRepository attemptRepository;
    private final IdempotencyService idempotencyService;
    private final ProviderCircuitBreaker circuitBreaker;
    private final ExponentialBackoffRetry retryPolicy;
    private final ProviderMetricsTracker metricsTracker;
    private final ProviderGatewayClient gatewayClient;
    private final Map<RoutingStrategyType, RoutingStrategy> strategies;

    public RoutingOrchestratorService(
            PaymentProviderRepository providerRepository,
            RoutingTransactionRepository transactionRepository,
            ProviderAttemptRepository attemptRepository,
            IdempotencyService idempotencyService,
            ProviderCircuitBreaker circuitBreaker,
            ExponentialBackoffRetry retryPolicy,
            ProviderMetricsTracker metricsTracker,
            ProviderGatewayClient gatewayClient,
            List<RoutingStrategy> strategyList) {
        this.providerRepository = providerRepository;
        this.transactionRepository = transactionRepository;
        this.attemptRepository = attemptRepository;
        this.idempotencyService = idempotencyService;
        this.circuitBreaker = circuitBreaker;
        this.retryPolicy = retryPolicy;
        this.metricsTracker = metricsTracker;
        this.gatewayClient = gatewayClient;
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(RoutingStrategy::type, Function.identity()));
    }

    @Transactional
    public Result<RoutePaymentResponse, ApiError> routePayment(RoutePaymentRequest request, String idempotencyKey) {
        Optional<Result<RoutePaymentResponse, ApiError>> existing =
                idempotencyService.findExisting(idempotencyKey, request, RoutePaymentResponse.class);
        if (existing.isPresent()) {
            return existing.get();
        }

        long routeStartNanos = System.nanoTime();
        RoutingStrategyType strategyType = request.effectiveStrategy();
        RoutingStrategy strategy = strategies.get(strategyType);

        List<PaymentProvider> eligible = providerRepository.findByEnabledTrue().stream()
                .filter(p -> circuitBreaker.allowRequest(p.getCode()))
                .toList();

        if (eligible.isEmpty()) {
            return Result.err(ApiError.unavailable("No healthy payment providers available"));
        }

        RoutingDecision decision = strategy.rank(eligible);
        double routingOverheadMs = (System.nanoTime() - routeStartNanos) / 1_000_000.0;

        RoutingTransaction tx = transactionRepository.save(new RoutingTransaction(
                idempotencyKey, request.amount(), request.currency().toUpperCase(),
                request.paymentMethod().toUpperCase(), strategyType));

        int totalAttempts = 0;
        for (PaymentProvider provider : decision.rankedProviders()) {
            for (int attempt = 1; attempt <= retryPolicy.getMaxAttempts(); attempt++) {
                totalAttempts++;
                ProviderGatewayClient.ExecutionResult exec = gatewayClient.execute(
                        provider, request.amount(), request.paymentMethod());

                attemptRepository.save(new ProviderAttempt(
                        tx.getId(), provider.getCode(), totalAttempts,
                        exec.success(), exec.latencyMs(), exec.errorMessage()));

                if (exec.success()) {
                    circuitBreaker.recordSuccess(provider.getCode());
                    metricsTracker.recordSuccess(provider.getCode(), exec.latencyMs());
                    tx.completeSuccess(provider.getCode(), exec.reference(), totalAttempts, routingOverheadMs);
                    transactionRepository.save(tx);

                    RoutePaymentResponse response = new RoutePaymentResponse(
                            tx.getId(), tx.getStatus(), strategyType, provider.getCode(),
                            exec.reference(), totalAttempts, routingOverheadMs, decision.reason());
                    idempotencyService.store(idempotencyKey, request, response);
                    return Result.ok(response);
                }

                circuitBreaker.recordFailure(provider.getCode());
                metricsTracker.recordFailure(provider.getCode(), exec.latencyMs());
                if (attempt < retryPolicy.getMaxAttempts()) {
                    retryPolicy.sleepBackoff(attempt);
                }
            }
        }

        tx.completeFailure(totalAttempts, routingOverheadMs);
        transactionRepository.save(tx);
        return Result.err(ApiError.unavailable("All providers failed after " + totalAttempts + " attempts"));
    }

    @Transactional(readOnly = true)
    public List<ProviderAttemptResponse> getAttempts(UUID transactionId) {
        return attemptRepository.findByTransactionIdOrderByAttemptNumberAsc(transactionId).stream()
                .map(ProviderAttemptResponse::from)
                .toList();
    }
}
