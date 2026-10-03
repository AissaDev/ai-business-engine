package com.aibusinessengine;

import com.aibusinessengine.safeexecution.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SafeExecutionEntityTest {
    @Test
    void lifecycleIsExplicit() {
        var plan = new SafeExecutionPlanEntity("key", "build_bank_reconciliation", RiskLevel.HIGH,
                SafeExecutionStatus.PENDING_APPROVAL, true, true, "alice", "WRITE_RECONCILIATION",
                "{}", "dummy-checksum", "exec-1", "1.0.0", "qwen3:8b");

        plan.approve("bob");
        assertThat(plan.getStatus()).isEqualTo(SafeExecutionStatus.APPROVED);
        plan.execute("{\"appliedCount\":1}");
        assertThat(plan.getStatus()).isEqualTo(SafeExecutionStatus.EXECUTED);
    }
}
