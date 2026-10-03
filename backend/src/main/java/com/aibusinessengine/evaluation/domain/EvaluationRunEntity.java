package com.aibusinessengine.evaluation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "evaluation_runs")
public class EvaluationRunEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String datasetKey;

    @Column(nullable = false, length = 120)
    private String capability;

    @Column(length = 120)
    private String knowledgeVersion;

    @Column(length = 120)
    private String model;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(nullable = false)
    private int totalCases;

    @Column(nullable = false)
    private int passedCases;

    @Column(nullable = false)
    private int failedCases;

    @Column(nullable = false)
    private double score;

    @Column(nullable = false)
    private double statusAccuracy;

    @Column(nullable = false)
    private double matchAccuracy;

    @Column(nullable = false)
    private double meanConfidenceOnCorrect;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant finishedAt;

    @Lob
    @Column(nullable = false)
    private String reportJson;

    protected EvaluationRunEntity() {}

    public EvaluationRunEntity(String datasetKey, String capability, String knowledgeVersion, String model,
                               String status, int totalCases, int passedCases, int failedCases,
                               double score, double statusAccuracy, double matchAccuracy,
                               double meanConfidenceOnCorrect, Instant startedAt, String reportJson) {
        this.datasetKey = datasetKey;
        this.capability = capability;
        this.knowledgeVersion = knowledgeVersion;
        this.model = model;
        this.status = status;
        this.totalCases = totalCases;
        this.passedCases = passedCases;
        this.failedCases = failedCases;
        this.score = score;
        this.statusAccuracy = statusAccuracy;
        this.matchAccuracy = matchAccuracy;
        this.meanConfidenceOnCorrect = meanConfidenceOnCorrect;
        this.startedAt = startedAt;
        this.reportJson = reportJson;
    }

    public void finish(String status, int passedCases, int failedCases, double score,
                       double statusAccuracy, double matchAccuracy, double meanConfidenceOnCorrect,
                       String reportJson) {
        this.status = status;
        this.passedCases = passedCases;
        this.failedCases = failedCases;
        this.score = score;
        this.statusAccuracy = statusAccuracy;
        this.matchAccuracy = matchAccuracy;
        this.meanConfidenceOnCorrect = meanConfidenceOnCorrect;
        this.reportJson = reportJson;
        this.finishedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getDatasetKey() { return datasetKey; }
    public String getCapability() { return capability; }
    public String getKnowledgeVersion() { return knowledgeVersion; }
    public String getModel() { return model; }
    public String getStatus() { return status; }
    public int getTotalCases() { return totalCases; }
    public int getPassedCases() { return passedCases; }
    public int getFailedCases() { return failedCases; }
    public double getScore() { return score; }
    public double getStatusAccuracy() { return statusAccuracy; }
    public double getMatchAccuracy() { return matchAccuracy; }
    public double getMeanConfidenceOnCorrect() { return meanConfidenceOnCorrect; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public String getReportJson() { return reportJson; }

    public void setKnowledgeVersion(String knowledgeVersion) { this.knowledgeVersion = knowledgeVersion; }
    public void setModel(String model) { this.model = model; }
}
