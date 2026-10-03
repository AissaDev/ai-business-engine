package com.aibusinessengine.ai;

import com.aibusinessengine.domain.ReconciliationLine;

import java.util.List;

public record AiReconciliationResult(
        String executionId,
        String capability,
        String knowledgeVersion,
        String model,
        String summary,
        double overallConfidence,
        List<ReconciliationLine> lines,
        List<String> warnings,
        List<String> knowledgeSources
) {}
