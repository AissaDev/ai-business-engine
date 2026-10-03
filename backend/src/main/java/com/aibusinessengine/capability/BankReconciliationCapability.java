package com.aibusinessengine.capability;

import com.aibusinessengine.ai.BusinessAiEngine;
import com.aibusinessengine.reconciliation.AccountingEntryRepository;
import com.aibusinessengine.reconciliation.BankTransactionRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class BankReconciliationCapability implements BusinessCapabilityHandler {
    private final BusinessAiEngine businessAiEngine;
    private final BankTransactionRepository bankTransactionRepository;
    private final AccountingEntryRepository accountingEntryRepository;

    public BankReconciliationCapability(BusinessAiEngine businessAiEngine,
                                         BankTransactionRepository bankTransactionRepository,
                                         AccountingEntryRepository accountingEntryRepository) {
        this.businessAiEngine = businessAiEngine;
        this.bankTransactionRepository = bankTransactionRepository;
        this.accountingEntryRepository = accountingEntryRepository;
    }

    @Override
    public String capabilityName() {
        return "build_bank_reconciliation";
    }

    @Override
    public CapabilityExecutionResult execute(Map<String, String> parameters) {
        LocalDate from = parseDate(parameters.get("from"));
        LocalDate to = parseDate(parameters.get("to"));

        var bank = bankTransactionRepository.findAllByOrderByTransactionDateDesc();
        var accounting = accountingEntryRepository.findAllByOrderByEntryDateDesc();

        if (from != null) {
            bank = bank.stream().filter(x -> !x.getTransactionDate().isBefore(from)).toList();
            accounting = accounting.stream().filter(x -> !x.getEntryDate().isBefore(from)).toList();
        }
        if (to != null) {
            bank = bank.stream().filter(x -> !x.getTransactionDate().isAfter(to)).toList();
            accounting = accounting.stream().filter(x -> !x.getEntryDate().isAfter(to)).toList();
        }

        var result = businessAiEngine.executeReconciliation(bank, accounting);
        return new CapabilityExecutionResult(
                result.executionId(),
                capabilityName(),
                result.summary(),
                result,
                result.knowledgeSources(),
                result.knowledgeVersion(),
                result.model());
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return LocalDate.parse(raw);
    }
}
