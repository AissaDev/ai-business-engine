package com.aibusinessengine.evaluation.domain;

import java.time.Instant;

public record EvaluationRunSummary(
        long id,
        String datasetKey,
        String capability,
        String knowledgeVersion,
        String model,
        String status,
        int totalCases,
        int passedCases,
        int failedCases,
        double score,
        double statusAccuracy,
        double matchAccuracy,
        double meanConfidenceOnCorrect,
        Instant startedAt,
        Instant finishedAt
) {}
