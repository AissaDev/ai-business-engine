package com.aibusinessengine.evaluation.repository;

import com.aibusinessengine.evaluation.domain.EvaluationRunEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluationRunRepository extends JpaRepository<EvaluationRunEntity, Long> {
    List<EvaluationRunEntity> findTop20ByOrderByStartedAtDesc();
}
