package com.aibusinessengine.evaluation.domain;

import java.util.List;

public record EvaluationReport(
        String datasetKey,
        String capability,
        String knowledgeVersion,
        String model,
        int totalCases,
        int passedCases,
        int failedCases,
        double score,
        double statusAccuracy,
        double matchAccuracy,
        double meanConfidenceOnCorrect,
        List<EvaluationCaseResult> cases,
        List<String> warnings
) {}
