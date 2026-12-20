package com.sanatan.routex.repository;

import com.sanatan.routex.domain.entity.ProviderAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProviderAttemptRepository extends JpaRepository<ProviderAttempt, UUID> {
    List<ProviderAttempt> findByTransactionIdOrderByAttemptNumberAsc(UUID transactionId);
}
