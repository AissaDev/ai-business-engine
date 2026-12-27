package com.aibusinessengine.safeexecution;

import com.aibusinessengine.capability.BusinessCapabilityGateway;
import com.aibusinessengine.knowledge.domain.KnowledgeLifecycleStatus;
import com.aibusinessengine.knowledge.repository.BusinessKnowledgeVersionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class SafeExecutionService {
    private final BusinessCapabilityGateway gateway;
    private final BusinessKnowledgeVersionRepository knowledgeRepository;
    private final SafeMutationRegistry mutationRegistry;
    private final SafeExecutionPolicyService policy;
    private final SafeExecutionPlanRepository planRepository;
    private final SafeExecutionAuditRepository auditRepository;
    private final ObjectMapper objectMapper;
    private final boolean writesEnabled;

    public SafeExecutionService(BusinessCapabilityGateway gateway,
                                BusinessKnowledgeVersionRepository knowledgeRepository,
                                SafeMutationRegistry mutationRegistry,
                                SafeExecutionPolicyService policy,
                                SafeExecutionPlanRepository planRepository,
                                SafeExecutionAuditRepository auditRepository,
                                ObjectMapper objectMapper,
                                @Value("${app.safe-execution.writes-enabled:false}") boolean writesEnabled) {
        this.gateway = gateway;
        this.knowledgeRepository = knowledgeRepository;
        this.mutationRegistry = mutationRegistry;
        this.policy = policy;
        this.planRepository = planRepository;
        this.auditRepository = auditRepository;
        this.objectMapper = objectMapper;
        this.writesEnabled = writesEnabled;
    }

    @Transactional
    public SafeExecutionPlanResponse plan(SafeExecutionRequest request) {
        if (request.writeRequested()) {
            requireWritesEnabled();
        }
        var existing = planRepository.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            return response(existing.get());
        }

        policy.authorizePlanning(request.capability(), request.writeRequested(), request.roles());
        var risk = policy.classify(request.capability(), request.writeRequested());
        var capabilityResult = gateway.execute(request.capability(), request.parameters());
        var requiresApproval = policy.requiresApproval(risk);
        var initialStatus = request.writeRequested()
                ? (requiresApproval ? SafeExecutionStatus.PENDING_APPROVAL : SafeExecutionStatus.PROPOSED)
                : SafeExecutionStatus.EXECUTED;

        var decisionJson = writeJson(capabilityResult.payload());
        var plan = new SafeExecutionPlanEntity(
                request.idempotencyKey(),
                request.capability(),
                risk,
                initialStatus,
                request.writeRequested(),
                requiresApproval,
                request.requestedBy(),
                String.join(",", request.roles()),
                writeJson(request.parameters()),
                decisionJson,
                sha256(decisionJson),
                capabilityResult.executionId(),
                capabilityResult.knowledgeVersion(),
                capabilityResult.model());

        if (!request.writeRequested()) {
            plan.execute(decisionJson);
        }

        var saved = planRepository.save(plan);
        audit(saved, "PLAN_CREATED", request.requestedBy(),
                "risk=%s, writeRequested=%s, approvalRequired=%s, knowledgeVersion=%s".formatted(
                        risk, request.writeRequested(), plan.isRequiresApproval(), plan.getKnowledgeVersion()));

        if (!request.writeRequested()) {
            audit(saved, "READ_ONLY_EXECUTED", request.requestedBy(), "No business state mutation was requested");
            return response(saved);
        }

        if (!requiresApproval) {
            policy.authorizeExecution(saved, request.roles());
            try {
                ensureKnowledgeFresh(saved);
                if (!sha256(saved.getDecisionJson()).equals(saved.getDecisionSha256())) {
                    throw new IllegalStateException("AI decision payload checksum changed before automatic execution");
                }
                var appliedCount = apply(saved);
                saved.execute(writeJson(Map.of(
                        "appliedCount", appliedCount,
                        "executedBy", request.requestedBy(),
                        "capability", saved.getCapability(),
                        "knowledgeVersion", saved.getKnowledgeVersion())));
                saved = planRepository.save(saved);
                audit(saved, "AUTO_EXECUTED", request.requestedBy(), "Risk policy permits automatic execution. appliedCount=" + appliedCount);
            } catch (Exception e) {
                saved.fail(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
                saved = planRepository.save(saved);
                audit(saved, "FAILED", request.requestedBy(), saved.getFailureReason());
                throw e;
            }
        }
        return response(saved);
    }

    @Transactional
    public SafeExecutionPlanResponse approve(long id, String actor, List<String> roles) {
        requireWritesEnabled();
        var plan = require(id);
        if (!plan.isRequiresApproval()) {
            throw new IllegalStateException("This execution does not require approval");
        }
        if (plan.getStatus() != SafeExecutionStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Only PENDING_APPROVAL plans can be approved");
        }
        policy.authorizeApproval(plan, actor, roles);
        plan.approve(actor);
        var saved = planRepository.save(plan);
        audit(saved, "APPROVED", actor, "Human approval granted");
        return response(saved);
    }

    @Transactional
    public SafeExecutionPlanResponse reject(long id, String actor, String reason, List<String> roles) {
        requireWritesEnabled();
        var plan = require(id);
        policy.authorizeApproval(plan, actor, roles);
        if (plan.getStatus() != SafeExecutionStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Only PENDING_APPROVAL plans can be rejected");
        }
        plan.reject(reason == null || reason.isBlank() ? "Rejected by approver" : reason);
        var saved = planRepository.save(plan);
        audit(saved, "REJECTED", actor, saved.getRejectionReason());
        return response(saved);
    }

    @Transactional
    public SafeExecutionPlanResponse execute(long id, String actor, List<String> roles) {
        requireWritesEnabled();
        var plan = require(id);
        policy.authorizeExecution(plan, roles);

        if (!plan.isWriteRequested()) {
            return response(plan);
        }
        if (plan.getStatus() != SafeExecutionStatus.APPROVED) {
            throw new IllegalStateException("Write execution requires APPROVED status");
        }

        var currentKnowledge = knowledgeRepository
                .findFirstByCapabilityAndStatusOrderByPublishedAtDesc(plan.getCapability(), KnowledgeLifecycleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalStateException("No published knowledge exists for " + plan.getCapability()));

        if (plan.getKnowledgeVersion() == null || !plan.getKnowledgeVersion().equals(currentKnowledge.getVersion())) {
            plan.stale("Published knowledge changed after approval. Re-plan and re-approve the AI decision.");
            var saved = planRepository.save(plan);
            audit(saved, "STALE", actor, saved.getFailureReason());
            return response(saved);
        }

        if (!sha256(plan.getDecisionJson()).equals(plan.getDecisionSha256())) {
            plan.stale("AI decision payload checksum changed after approval. Re-plan and re-approve the decision.");
            var saved = planRepository.save(plan);
            audit(saved, "DECISION_TAMPER_DETECTED", actor, saved.getFailureReason());
            return response(saved);
        }

        try {
            var appliedCount = apply(plan);
            plan.execute(writeJson(Map.of(
                    "appliedCount", appliedCount,
                    "executedBy", actor,
                    "capability", plan.getCapability(),
                    "knowledgeVersion", plan.getKnowledgeVersion())));
            var saved = planRepository.save(plan);
            audit(saved, "EXECUTED", actor, "Business state mutated. appliedCount=" + appliedCount);
            return response(saved);
        } catch (Exception e) {
            plan.fail(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            var saved = planRepository.save(plan);
            audit(saved, "FAILED", actor, saved.getFailureReason());
            throw e;
        }
    }

    public SafeExecutionPlanResponse get(long id) {
        return response(require(id));
    }

    public List<SafeExecutionPlanResponse> recent() {
        return planRepository.findTop50ByOrderByCreatedAtDesc().stream().map(this::response).toList();
    }

    public List<SafeExecutionAuditResponse> audit(long id) {
        require(id);
        return auditRepository.findByPlanIdOrderByOccurredAtAsc(id).stream()
                .map(a -> new SafeExecutionAuditResponse(a.getId(), a.getEventType(), a.getActor(), a.getOccurredAt(), a.getDetails()))
                .toList();
    }


    private void requireWritesEnabled() {
        if (!writesEnabled) {
            throw new IllegalStateException("Safe execution writes are disabled. An authenticated server-side authorization provider is required before enabling them.");
        }
    }

    private void ensureKnowledgeFresh(SafeExecutionPlanEntity plan) {
        var currentKnowledge = knowledgeRepository
                .findFirstByCapabilityAndStatusOrderByPublishedAtDesc(plan.getCapability(), KnowledgeLifecycleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalStateException("No published knowledge exists for " + plan.getCapability()));
        if (plan.getKnowledgeVersion() == null || !plan.getKnowledgeVersion().equals(currentKnowledge.getVersion())) {
            throw new IllegalStateException("Business knowledge changed after AI decision; execution must be planned again");
        }
    }

    private String sha256(String source) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute decision checksum", e);
        }
    }

    private int apply(SafeExecutionPlanEntity plan) {
        return mutationRegistry.apply(plan.getCapability(), plan.getDecisionJson());
    }

    private SafeExecutionPlanEntity require(long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Safe execution plan not found: " + id));
    }

    private void audit(SafeExecutionPlanEntity plan, String type, String actor, String details) {
        auditRepository.save(new SafeExecutionAuditEntity(plan.getId(), type, actor, details));
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialize safe execution payload", e);
        }
    }

    private SafeExecutionPlanResponse response(SafeExecutionPlanEntity entity) {
        return new SafeExecutionPlanResponse(
                entity.getId(), entity.getIdempotencyKey(), entity.getCapability(), entity.getRiskLevel().name(),
                entity.getStatus().name(), entity.isWriteRequested(), entity.isRequiresApproval(), entity.getRequestedBy(),
                entity.getApprovedBy(), entity.getExecutionId(), entity.getKnowledgeVersion(), entity.getModel(),
                entity.getCreatedAt(), entity.getApprovedAt(), entity.getExecutedAt(), entity.getRejectionReason(),
                entity.getFailureReason(), entity.getDecisionJson(),
                auditRepository.findByPlanIdOrderByOccurredAtAsc(entity.getId()).stream().map(
                        a -> new SafeExecutionAuditResponse(a.getId(), a.getEventType(), a.getActor(), a.getOccurredAt(), a.getDetails())
                ).toList());
    }

    public record SafeExecutionPlanResponse(
            long id,
            String idempotencyKey,
            String capability,
            String riskLevel,
            String status,
            boolean writeRequested,
            boolean requiresApproval,
            String requestedBy,
            String approvedBy,
            String executionId,
            String knowledgeVersion,
            String model,
            java.time.Instant createdAt,
            java.time.Instant approvedAt,
            java.time.Instant executedAt,
            String rejectionReason,
            String failureReason,
            String decisionJson,
            List<SafeExecutionAuditResponse> audit
    ) {}

    public record SafeExecutionAuditResponse(
            long id,
            String eventType,
            String actor,
            java.time.Instant occurredAt,
            String details
    ) {}
}
