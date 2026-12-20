package com.sanatan.routex.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sanatan.routex.common.ApiError;
import com.sanatan.routex.common.Result;
import com.sanatan.routex.domain.entity.IdempotencyKey;
import com.sanatan.routex.repository.IdempotencyKeyRepository;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class IdempotencyService {

    private final IdempotencyKeyRepository repository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyKeyRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public <T> Optional<Result<T, ApiError>> findExisting(String key, Object payload, Class<T> type) {
        Optional<IdempotencyKey> found = repository.findById(key);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        IdempotencyKey record = found.get();
        if (!record.getRequestHash().equals(sha256(payload))) {
            return Optional.of(Result.err(ApiError.conflict(
                    "Idempotency-Key reused with different request payload")));
        }
        try {
            return Optional.of(Result.ok(objectMapper.readValue(record.getResponseBody(), type)));
        } catch (JsonProcessingException e) {
            return Optional.of(Result.err(ApiError.conflict("Stored response cannot be parsed")));
        }
    }

    public void store(String key, Object payload, Object response) {
        try {
            String body = objectMapper.writeValueAsString(response);
            repository.save(new IdempotencyKey(key, sha256(payload), body));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize idempotent response", e);
        }
    }

    private String sha256(Object payload) {
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(payload);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (JsonProcessingException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to compute request hash", e);
        }
    }
}
