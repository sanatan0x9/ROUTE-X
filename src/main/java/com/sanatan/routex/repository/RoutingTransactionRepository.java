package com.sanatan.routex.repository;

import com.sanatan.routex.domain.entity.RoutingTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoutingTransactionRepository extends JpaRepository<RoutingTransaction, UUID> {
    Optional<RoutingTransaction> findByIdempotencyKey(String idempotencyKey);
}
