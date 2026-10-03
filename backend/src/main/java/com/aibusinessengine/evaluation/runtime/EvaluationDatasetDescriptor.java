package com.aibusinessengine.evaluation.runtime;

public record EvaluationDatasetDescriptor(
        String datasetKey,
        String capability,
        String description,
        int caseCount
) {}
