package com.aibusinessengine.ai;

import com.aibusinessengine.domain.BankTransaction;
import com.aibusinessengine.domain.AccountingEntry;
import com.aibusinessengine.domain.ReconciliationStatus;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;

@Component
public class ReconciliationResultValidator {

    public void validate(AiReconciliationModelResult result, List<BankTransaction> bankTransactions, List<AccountingEntry> accountingEntries) {
        if (result == null) {
            throw new IllegalStateException("AI returned no reconciliation result");
        }
        if (result.overallConfidence() < 0 || result.overallConfidence() > 1) {
            throw new IllegalStateException("AI overall confidence must be between 0 and 1");
        }
        if (result.lines() == null) {
            throw new IllegalStateException("AI returned no reconciliation lines");
        }

        var expectedBankIds = bankTransactions.stream().map(BankTransaction::getId).collect(java.util.stream.Collectors.toSet());
        var expectedAccountingIds = accountingEntries.stream().map(AccountingEntry::getId).collect(java.util.stream.Collectors.toSet());
        var seenBankIds = new HashSet<Long>();
        var seenAccountingIds = new HashSet<Long>();

        for (var line : result.lines()) {
            if (!expectedBankIds.contains(line.bankTransactionId())) {
                throw new IllegalStateException("AI returned an unknown bank transaction id: " + line.bankTransactionId());
            }
            if (!seenBankIds.add(line.bankTransactionId())) {
                throw new IllegalStateException("AI returned duplicate bank transaction id: " + line.bankTransactionId());
            }
            if (line.status() == null) {
                throw new IllegalStateException("AI returned a line without status");
            }
            if (line.confidence() < 0 || line.confidence() > 1) {
                throw new IllegalStateException("AI line confidence must be between 0 and 1");
            }
            if (line.status() != ReconciliationStatus.MATCHED && line.accountingEntryId() != null) {
                throw new IllegalStateException("REVIEW and UNMATCHED lines must not contain an accounting entry id");
            }
            if (line.status() == ReconciliationStatus.MATCHED && line.accountingEntryId() == null) {
                throw new IllegalStateException("MATCHED line must have an accounting entry id");
            }
            if (line.accountingEntryId() != null && !expectedAccountingIds.contains(line.accountingEntryId())) {
                throw new IllegalStateException("AI returned an unknown accounting entry id: " + line.accountingEntryId());
            }
            if (line.accountingEntryId() != null && !seenAccountingIds.add(line.accountingEntryId())) {
                throw new IllegalStateException("AI assigned the same accounting entry more than once: " + line.accountingEntryId());
            }
        }

        if (!seenBankIds.equals(expectedBankIds)) {
            throw new IllegalStateException("AI must return exactly one decision for every bank transaction");
        }
    }
}
