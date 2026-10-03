package com.aibusinessengine.safeexecution;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SafeExecutionPolicyService {

    public RiskLevel classify(String capability, boolean writeRequested) {
        if (!writeRequested) {
            return RiskLevel.READ_ONLY;
        }
        return switch (capability) {
            case "build_bank_reconciliation" -> RiskLevel.HIGH;
            default -> RiskLevel.MEDIUM;
        };
    }

    public void authorizePlanning(String capability, boolean writeRequested, List<String> roles) {
        if (!writeRequested) {
            return;
        }
        requireRole(roles, "WRITE_RECONCILIATION", "Writing reconciliation state requires WRITE_RECONCILIATION");
    }

    public void authorizeApproval(SafeExecutionPlanEntity plan, String actor, List<String> roles) {
        requireRole(roles, "APPROVE_AI_ACTION", "Approval requires APPROVE_AI_ACTION");
        if (plan.getRequestedBy().equals(actor)) {
            throw new SecurityException("Separation of duties: requester cannot approve their own AI action");
        }
    }

    public void authorizeExecution(SafeExecutionPlanEntity plan, List<String> roles) {
        requireRole(roles, "WRITE_RECONCILIATION", "Execution requires WRITE_RECONCILIATION");
    }

    public void requireRole(List<String> roles, String role, String message) {
        if (roles == null || !roles.contains(role)) {
            throw new SecurityException(message);
        }
    }

    public boolean requiresApproval(RiskLevel riskLevel) {
        return riskLevel == RiskLevel.HIGH || riskLevel == RiskLevel.CRITICAL;
    }
}
