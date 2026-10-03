package com.aibusinessengine.ai;

import com.aibusinessengine.domain.ReconciliationLine;

import java.util.List;

/**
 * Exact schema the LLM is responsible for producing.
 * Technical execution metadata is deliberately kept outside this model result.
 */
public record AiReconciliationModelResult(
        String summary,
        double overallConfidence,
        List<ReconciliationLine> lines,
        List<String> warnings
) {}
