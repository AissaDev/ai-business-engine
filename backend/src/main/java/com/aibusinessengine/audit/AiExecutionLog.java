package com.aibusinessengine.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_execution_logs")
public class AiExecutionLog {
    @Id
    private String id;
    private String capability;
    private String knowledgeVersion;
    @Column(name = "model_name")
    private String model;
    private Instant startedAt;
    private Instant completedAt;
    private String status;
    private Integer bankTransactionCount;
    private Integer accountingEntryCount;
    private String summary;
    private String errorMessage;

    protected AiExecutionLog() {}

    public AiExecutionLog(String capability, String knowledgeVersion, String model,
                          int bankTransactionCount, int accountingEntryCount) {
        this.id = UUID.randomUUID().toString();
        this.capability = capability;
        this.knowledgeVersion = knowledgeVersion;
        this.model = model;
        this.bankTransactionCount = bankTransactionCount;
        this.accountingEntryCount = accountingEntryCount;
        this.startedAt = Instant.now();
        this.status = "RUNNING";
    }

    public String getId() { return id; }
    public String getCapability() { return capability; }
    public String getKnowledgeVersion() { return knowledgeVersion; }
    public String getModel() { return model; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public String getStatus() { return status; }
    public Integer getBankTransactionCount() { return bankTransactionCount; }
    public Integer getAccountingEntryCount() { return accountingEntryCount; }
    public String getSummary() { return summary; }
    public String getErrorMessage() { return errorMessage; }

    public void complete(String summary) {
        this.status = "COMPLETED";
        this.summary = summary;
        this.completedAt = Instant.now();
    }

    public void fail(String errorMessage) {
        this.status = "FAILED";
        this.errorMessage = errorMessage;
        this.completedAt = Instant.now();
    }
}
