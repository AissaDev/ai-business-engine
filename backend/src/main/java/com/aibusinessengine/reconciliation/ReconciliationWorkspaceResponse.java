package com.aibusinessengine.reconciliation;

import com.aibusinessengine.domain.AccountingEntry;
import com.aibusinessengine.domain.BankTransaction;

import java.util.List;

public record ReconciliationWorkspaceResponse(
        List<BankTransaction> bankTransactions,
        List<AccountingEntry> accountingEntries,
        long reconciledCount,
        long pendingCount
) {}
