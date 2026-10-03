package com.aibusinessengine.evaluation.domain;

import com.aibusinessengine.domain.ReconciliationStatus;

import java.util.List;

public record GoldenReconciliationDataset(
        String datasetKey,
        String capability,
        String description,
        List<GoldenReconciliationCase> cases
) {
    public record GoldenReconciliationCase(
            String caseId,
            String bankExternalId,
            ReconciliationStatus expectedStatus,
            String expectedAccountingReference
    ) {}
}
