package com.sanatan.routex.controller;

import com.sanatan.routex.common.ApiResponse;
import com.sanatan.routex.dto.ProviderResponse;
import com.sanatan.routex.dto.RegisterProviderRequest;
import com.sanatan.routex.dto.UpdateProviderWeightRequest;
import com.sanatan.routex.service.ProviderRegistryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/providers")
public class ProviderController {

    private final ProviderRegistryService registryService;

    public ProviderController(ProviderRegistryService registryService) {
        this.registryService = registryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProviderResponse>>> listAll() {
        return ResponseEntity.ok(ApiResponse.success(registryService.listAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProviderResponse>> register(@Valid @RequestBody RegisterProviderRequest request) {
        return registryService.register(request).fold(
                ok -> ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(ok)),
                err -> ResponseEntity.status(err.status()).body(ApiResponse.failure(err))
        );
    }

    @PatchMapping("/{code}/weight")
    public ResponseEntity<ApiResponse<ProviderResponse>> updateWeight(
            @PathVariable String code,
            @Valid @RequestBody UpdateProviderWeightRequest request) {
        return registryService.updateWeight(code, request.weight()).fold(
                ok -> ResponseEntity.ok(ApiResponse.success(ok)),
                err -> ResponseEntity.status(err.status()).body(ApiResponse.failure(err))
        );
    }
}
