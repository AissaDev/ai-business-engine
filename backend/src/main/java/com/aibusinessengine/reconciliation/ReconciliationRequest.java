package com.aibusinessengine.reconciliation;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReconciliationRequest(
        LocalDate from,
        LocalDate to,
        @NotNull Long accountId
) {}
