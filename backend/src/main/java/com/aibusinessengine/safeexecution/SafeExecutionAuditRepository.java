package com.aibusinessengine.safeexecution;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SafeExecutionAuditRepository extends JpaRepository<SafeExecutionAuditEntity, Long> {
    List<SafeExecutionAuditEntity> findByPlanIdOrderByOccurredAtAsc(Long planId);
}
