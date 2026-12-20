package com.sanatan.routex.common;

import org.springframework.http.HttpStatus;

public record ApiError(String code, String message, HttpStatus status) {
    public static ApiError notFound(String msg) { return new ApiError("NOT_FOUND", msg, HttpStatus.NOT_FOUND); }
    public static ApiError conflict(String msg) { return new ApiError("CONFLICT", msg, HttpStatus.CONFLICT); }
    public static ApiError badRequest(String msg) { return new ApiError("BAD_REQUEST", msg, HttpStatus.BAD_REQUEST); }
    public static ApiError unavailable(String msg) { return new ApiError("ALL_PROVIDERS_UNAVAILABLE", msg, HttpStatus.SERVICE_UNAVAILABLE); }
}
