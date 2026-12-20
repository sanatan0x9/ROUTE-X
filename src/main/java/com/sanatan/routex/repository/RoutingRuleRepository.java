package com.sanatan.routex.repository;

import com.sanatan.routex.domain.entity.RoutingRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoutingRuleRepository extends JpaRepository<RoutingRule, UUID> {
}
