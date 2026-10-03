package com.aibusinessengine.reconciliation;

import com.aibusinessengine.ai.AiReconciliationResult;
import com.aibusinessengine.domain.ReconciliationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReconciliationMutationService {
    private final BankTransactionRepository bankTransactionRepository;
    private final AccountingEntryRepository accountingEntryRepository;

    public ReconciliationMutationService(BankTransactionRepository bankTransactionRepository,
                                         AccountingEntryRepository accountingEntryRepository) {
        this.bankTransactionRepository = bankTransactionRepository;
        this.accountingEntryRepository = accountingEntryRepository;
    }

    @Transactional
    public int apply(AiReconciliationResult result) {
        int applied = 0;
        for (var line : result.lines()) {
            if (line.status() != ReconciliationStatus.MATCHED || line.accountingEntryId() == null) {
                continue;
            }
            var bank = bankTransactionRepository.findById(line.bankTransactionId())
                    .orElseThrow(() -> new IllegalStateException("Bank transaction not found: " + line.bankTransactionId()));
            var accounting = accountingEntryRepository.findById(line.accountingEntryId())
                    .orElseThrow(() -> new IllegalStateException("Accounting entry not found: " + line.accountingEntryId()));

            if (!bank.isReconciled() && !accounting.isReconciled()) {
                bank.markReconciled();
                accounting.markReconciled();
                applied++;
            }
        }
        bankTransactionRepository.flush();
        accountingEntryRepository.flush();
        return applied;
    }
}
