package com.aibusinessengine.safeexecution;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SafeExecutionPlanRepository extends JpaRepository<SafeExecutionPlanEntity, Long> {
    Optional<SafeExecutionPlanEntity> findByIdempotencyKey(String idempotencyKey);
    List<SafeExecutionPlanEntity> findTop50ByOrderByCreatedAtDesc();
    List<SafeExecutionPlanEntity> findByStatusOrderByCreatedAtDesc(SafeExecutionStatus status);
    List<SafeExecutionPlanEntity> findByCapabilityAndStatusIn(String capability, List<SafeExecutionStatus> statuses);
}
