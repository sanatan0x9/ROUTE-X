package com.sanatan.routex.controller;

import com.sanatan.routex.common.ApiResponse;
import com.sanatan.routex.dto.ProviderAttemptResponse;
import com.sanatan.routex.dto.RoutePaymentRequest;
import com.sanatan.routex.dto.RoutePaymentResponse;
import com.sanatan.routex.service.RoutingOrchestratorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/route")
public class RoutingController {

    private final RoutingOrchestratorService orchestratorService;

    public RoutingController(RoutingOrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @PostMapping("/payments")
    public ResponseEntity<ApiResponse<RoutePaymentResponse>> routePayment(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody RoutePaymentRequest request) {
        return orchestratorService.routePayment(request, idempotencyKey).fold(
                ok -> ResponseEntity.ok(ApiResponse.success(ok)),
                err -> ResponseEntity.status(err.status()).body(ApiResponse.failure(err))
        );
    }

    @GetMapping("/transactions/{transactionId}/attempts")
    public ResponseEntity<ApiResponse<List<ProviderAttemptResponse>>> attempts(@PathVariable UUID transactionId) {
        return ResponseEntity.ok(ApiResponse.success(orchestratorService.getAttempts(transactionId)));
    }
}
