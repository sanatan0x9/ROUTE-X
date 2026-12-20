package com.sanatan.routex.controller;

import com.sanatan.routex.common.ApiResponse;
import com.sanatan.routex.dto.RoutingMetricsResponse;
import com.sanatan.routex.service.ProviderRegistryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/metrics")
public class MetricsController {

    private final ProviderRegistryService registryService;

    public MetricsController(ProviderRegistryService registryService) {
        this.registryService = registryService;
    }

    @GetMapping("/routing")
    public ResponseEntity<ApiResponse<RoutingMetricsResponse>> routingMetrics() {
        return ResponseEntity.ok(ApiResponse.success(registryService.snapshotMetrics()));
    }
}
