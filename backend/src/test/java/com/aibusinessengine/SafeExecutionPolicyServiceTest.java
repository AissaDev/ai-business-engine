package com.aibusinessengine;

import com.aibusinessengine.safeexecution.SafeExecutionPlanEntity;
import com.aibusinessengine.safeexecution.SafeExecutionPolicyService;
import com.aibusinessengine.safeexecution.SafeExecutionStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SafeExecutionPolicyServiceTest {
    private final SafeExecutionPolicyService policy = new SafeExecutionPolicyService();

    @Test
    void reconciliationWriteIsHighRiskAndRequiresApproval() {
        assertEquals(com.aibusinessengine.safeexecution.RiskLevel.HIGH,
                policy.classify("build_bank_reconciliation", true));
        assertTrue(policy.requiresApproval(com.aibusinessengine.safeexecution.RiskLevel.HIGH));
    }

    @Test
    void requesterCannotApproveOwnPlan() {
        var plan = new SafeExecutionPlanEntity("k", "build_bank_reconciliation",
                com.aibusinessengine.safeexecution.RiskLevel.HIGH,
                SafeExecutionStatus.PENDING_APPROVAL, true, true,
                "alice", "WRITE_RECONCILIATION", "{}", "{}", "exec",
                "1.0.0", "qwen3:8b");

        assertThrows(SecurityException.class,
                () -> policy.authorizeApproval(plan, "alice", List.of("APPROVE_AI_ACTION")));
    }
}
