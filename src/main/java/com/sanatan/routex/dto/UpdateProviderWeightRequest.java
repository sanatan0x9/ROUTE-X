package com.sanatan.routex.dto;

import jakarta.validation.constraints.Min;

public record UpdateProviderWeightRequest(@Min(0) int weight) {}
