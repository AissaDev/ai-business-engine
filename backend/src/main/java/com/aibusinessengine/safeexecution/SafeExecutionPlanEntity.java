package com.aibusinessengine.safeexecution;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "safe_execution_plans", uniqueConstraints = @UniqueConstraint(name = "uk_safe_exec_idempotency", columnNames = "idempotency_key"))
public class SafeExecutionPlanEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 200)
    private String idempotencyKey;

    @Column(nullable = false, length = 120)
    private String capability;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SafeExecutionStatus status;

    @Column(nullable = false)
    private boolean writeRequested;

    @Column(nullable = false)
    private boolean requiresApproval;

    @Column(nullable = false, length = 120)
    private String requestedBy;

    @Column(length = 2000)
    private String requestedRoles;

    @Column(length = 120)
    private String approvedBy;

    @Column(length = 120)
    private String executionId;

    @Column(length = 120)
    private String knowledgeVersion;

    @Column(length = 120)
    private String model;

    @Lob
    private String parametersJson;

    @Lob
    private String decisionJson;

    @Lob
    private String resultJson;

    @Column(length = 64, nullable = false)
    private String decisionSha256;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(length = 1000)
    private String failureReason;

    private Instant createdAt;
    private Instant approvedAt;
    private Instant executedAt;

    @Column(nullable = false)
    @Version
    private long version;

    protected SafeExecutionPlanEntity() {}

    public SafeExecutionPlanEntity(String idempotencyKey, String capability, RiskLevel riskLevel,
                                   SafeExecutionStatus status, boolean writeRequested, boolean requiresApproval,
                                   String requestedBy, String requestedRoles, String parametersJson,
                                   String decisionJson, String executionId, String knowledgeVersion, String model) {
        this(idempotencyKey, capability, riskLevel, status, writeRequested, requiresApproval, requestedBy,
                requestedRoles, parametersJson, decisionJson, sha256(decisionJson), executionId, knowledgeVersion, model);
    }

    public SafeExecutionPlanEntity(String idempotencyKey, String capability, RiskLevel riskLevel,
                                   SafeExecutionStatus status, boolean writeRequested, boolean requiresApproval,
                                   String requestedBy, String requestedRoles, String parametersJson,
                                   String decisionJson, String decisionSha256, String executionId, String knowledgeVersion, String model) {
        this.idempotencyKey = idempotencyKey;
        this.capability = capability;
        this.riskLevel = riskLevel;
        this.status = status;
        this.writeRequested = writeRequested;
        this.requiresApproval = requiresApproval;
        this.requestedBy = requestedBy;
        this.requestedRoles = requestedRoles;
        this.parametersJson = parametersJson;
        this.decisionJson = decisionJson;
        this.decisionSha256 = decisionSha256;
        this.executionId = executionId;
        this.knowledgeVersion = knowledgeVersion;
        this.model = model;
        this.createdAt = Instant.now();
        this.version = 0;
    }

    public void approve(String actor) {
        this.status = SafeExecutionStatus.APPROVED;
        this.approvedBy = actor;
        this.approvedAt = Instant.now();
    }

    public void reject(String reason) {
        this.status = SafeExecutionStatus.REJECTED;
        this.rejectionReason = reason;
    }

    public void execute(String resultJson) {
        this.status = SafeExecutionStatus.EXECUTED;
        this.resultJson = resultJson;
        this.executedAt = Instant.now();
    }

    public void fail(String reason) {
        this.status = SafeExecutionStatus.FAILED;
        this.failureReason = reason;
    }

    public void stale(String reason) {
        this.status = SafeExecutionStatus.STALE;
        this.failureReason = reason;
    }

    private static String sha256(String source) {
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256").digest(source.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute decision checksum", e);
        }
    }

    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getCapability() { return capability; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public SafeExecutionStatus getStatus() { return status; }
    public boolean isWriteRequested() { return writeRequested; }
    public boolean isRequiresApproval() { return requiresApproval; }
    public String getRequestedBy() { return requestedBy; }
    public String getRequestedRoles() { return requestedRoles; }
    public String getApprovedBy() { return approvedBy; }
    public String getExecutionId() { return executionId; }
    public String getKnowledgeVersion() { return knowledgeVersion; }
    public String getModel() { return model; }
    public String getParametersJson() { return parametersJson; }
    public String getDecisionJson() { return decisionJson; }
    public String getDecisionSha256() { return decisionSha256; }
    public String getResultJson() { return resultJson; }
    public String getRejectionReason() { return rejectionReason; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getApprovedAt() { return approvedAt; }
    public Instant getExecutedAt() { return executedAt; }
    public long getVersion() { return version; }
}
