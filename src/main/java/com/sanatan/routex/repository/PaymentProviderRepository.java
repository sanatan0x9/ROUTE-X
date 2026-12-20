package com.sanatan.routex.repository;

import com.sanatan.routex.domain.entity.PaymentProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentProviderRepository extends JpaRepository<PaymentProvider, UUID> {
    Optional<PaymentProvider> findByCode(String code);
    List<PaymentProvider> findByEnabledTrue();
}
