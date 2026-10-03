package com.aibusinessengine.evaluation.domain;

import com.aibusinessengine.domain.ReconciliationStatus;

public record EvaluationCaseResult(
        String caseId,
        String bankExternalId,
        ReconciliationStatus expectedStatus,
        ReconciliationStatus actualStatus,
        String expectedAccountingReference,
        String actualAccountingReference,
        double confidence,
        boolean statusCorrect,
        boolean matchCorrect,
        boolean passed,
        String reason
) {}
