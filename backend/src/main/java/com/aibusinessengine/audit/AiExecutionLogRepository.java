package com.aibusinessengine.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiExecutionLogRepository extends JpaRepository<AiExecutionLog, String> {
    List<AiExecutionLog> findTop20ByOrderByStartedAtDesc();
}
