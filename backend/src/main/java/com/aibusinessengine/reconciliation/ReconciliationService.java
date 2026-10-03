package com.aibusinessengine.reconciliation;

import com.aibusinessengine.ai.AiReconciliationResult;
import com.aibusinessengine.capability.BusinessCapabilityGateway;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ReconciliationService {
    private final BankTransactionRepository bankTransactionRepository;
    private final AccountingEntryRepository accountingEntryRepository;
    private final BusinessCapabilityGateway capabilityGateway;

    public ReconciliationService(BankTransactionRepository bankTransactionRepository,
                                 AccountingEntryRepository accountingEntryRepository,
                                 BusinessCapabilityGateway capabilityGateway) {
        this.bankTransactionRepository = bankTransactionRepository;
        this.accountingEntryRepository = accountingEntryRepository;
        this.capabilityGateway = capabilityGateway;
    }

    public ReconciliationWorkspaceResponse workspace() {
        var bank = bankTransactionRepository.findAllByOrderByTransactionDateDesc();
        var accounting = accountingEntryRepository.findAllByOrderByEntryDateDesc();
        var reconciled = bank.stream().filter(x -> x.isReconciled()).count();
        return new ReconciliationWorkspaceResponse(bank, accounting, reconciled, bank.size() - reconciled);
    }

    public AiReconciliationResult execute(ReconciliationRequest request) {
        var parameters = new java.util.HashMap<String, String>();
        if (request.from() != null) parameters.put("from", request.from().toString());
        if (request.to() != null) parameters.put("to", request.to().toString());
        var execution = capabilityGateway.execute("build_bank_reconciliation", parameters);
        return (AiReconciliationResult) execution.payload();
    }
}
