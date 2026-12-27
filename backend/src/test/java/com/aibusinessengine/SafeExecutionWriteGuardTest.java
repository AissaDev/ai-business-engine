package com.aibusinessengine;

import com.aibusinessengine.capability.BusinessCapabilityGateway;
import com.aibusinessengine.knowledge.repository.BusinessKnowledgeVersionRepository;
import com.aibusinessengine.safeexecution.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class SafeExecutionWriteGuardTest {

    private SafeExecutionService service(boolean writesEnabled) {
        return new SafeExecutionService(
                mock(BusinessCapabilityGateway.class),
                mock(BusinessKnowledgeVersionRepository.class),
                mock(SafeMutationRegistry.class),
                mock(SafeExecutionPolicyService.class),
                mock(SafeExecutionPlanRepository.class),
                mock(SafeExecutionAuditRepository.class),
                new ObjectMapper(),
                writesEnabled);
    }

    @Test
    void writePlanningIsDisabledByDefault() {
        var request = new SafeExecutionRequest(
                "build_bank_reconciliation", java.util.Map.of(), "alice",
                List.of("WRITE_RECONCILIATION"), true, "idempotency-key");

        assertThrows(IllegalStateException.class, () -> service(false).plan(request));
    }

    @Test
    void approvalIsDisabledByDefault() {
        assertThrows(IllegalStateException.class,
                () -> service(false).approve(1L, "approver", List.of("APPROVE_AI_ACTION")));
    }

    @Test
    void rejectionIsDisabledByDefault() {
        assertThrows(IllegalStateException.class,
                () -> service(false).reject(1L, "approver", "reason", List.of("APPROVE_AI_ACTION")));
    }

    @Test
    void executionIsDisabledByDefault() {
        assertThrows(IllegalStateException.class,
                () -> service(false).execute(1L, "operator", List.of("WRITE_RECONCILIATION")));
    }
}
