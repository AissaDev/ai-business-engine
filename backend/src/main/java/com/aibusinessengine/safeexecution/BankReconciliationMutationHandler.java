package com.aibusinessengine.safeexecution;

import com.aibusinessengine.ai.AiReconciliationResult;
import com.aibusinessengine.reconciliation.ReconciliationMutationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class BankReconciliationMutationHandler implements SafeMutationHandler {
    private final ReconciliationMutationService mutationService;
    private final ObjectMapper objectMapper;

    public BankReconciliationMutationHandler(ReconciliationMutationService mutationService,
                                             ObjectMapper objectMapper) {
        this.mutationService = mutationService;
        this.objectMapper = objectMapper;
    }

    @Override
    public String capabilityName() {
        return "build_bank_reconciliation";
    }

    @Override
    public int apply(String decisionJson) {
        try {
            var result = objectMapper.readValue(decisionJson, AiReconciliationResult.class);
            return mutationService.apply(result);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to apply the approved AI reconciliation decision", e);
        }
    }
}
