package com.aibusinessengine.domain;

public record ReconciliationLine(
        Long bankTransactionId,
        Long accountingEntryId,
        ReconciliationStatus status,
        double confidence,
        String reason
) {}
