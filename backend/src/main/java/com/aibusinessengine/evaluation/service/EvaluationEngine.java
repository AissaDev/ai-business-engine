package com.aibusinessengine.evaluation.service;

import com.aibusinessengine.evaluation.domain.EvaluationReport;
import com.aibusinessengine.evaluation.domain.EvaluationRunEntity;
import com.aibusinessengine.evaluation.domain.EvaluationRunSummary;
import com.aibusinessengine.evaluation.repository.EvaluationRunRepository;
import com.aibusinessengine.evaluation.runtime.EvaluationAdapterRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class EvaluationEngine {
    private final EvaluationAdapterRegistry adapterRegistry;
    private final EvaluationRunRepository runRepository;
    private final ObjectMapper objectMapper;

    public EvaluationEngine(
            EvaluationAdapterRegistry adapterRegistry,
            EvaluationRunRepository runRepository,
            ObjectMapper objectMapper) {
        this.adapterRegistry = adapterRegistry;
        this.runRepository = runRepository;
        this.objectMapper = objectMapper;
    }

    public EvaluationReport run(String datasetKey) {
        var descriptor = adapterRegistry.datasets().stream()
                .filter(dataset -> dataset.datasetKey().equals(datasetKey))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown evaluation dataset: " + datasetKey));

        var started = Instant.now();
        var placeholder = new EvaluationRunEntity(
                descriptor.datasetKey(), descriptor.capability(), null, null, "RUNNING",
                descriptor.caseCount(), 0, 0, 0, 0, 0, 0, started, "{}");
        var savedRun = runRepository.save(placeholder);

        try {
            var report = adapterRegistry.adapterForDataset(datasetKey).run(datasetKey);
            final String reportJson;
            try {
                reportJson = objectMapper.writeValueAsString(report);
            } catch (com.fasterxml.jackson.core.JsonProcessingException serializationError) {
                throw new IllegalStateException("Unable to serialize evaluation report", serializationError);
            }
            savedRun.finish(
                    report.passedCases() == report.totalCases() ? "PASSED" : "FAILED",
                    report.passedCases(),
                    report.failedCases(),
                    report.score(),
                    report.statusAccuracy(),
                    report.matchAccuracy(),
                    report.meanConfidenceOnCorrect(),
                    reportJson);
            // Persist AI provenance discovered by the capability adapter after execution.
            savedRun.setKnowledgeVersion(report.knowledgeVersion());
            savedRun.setModel(report.model());
            runRepository.save(savedRun);
            return report;
        } catch (Exception e) {
            savedRun.finish("ERROR", 0, descriptor.caseCount(), 0, 0, 0, 0,
                    objectMapper.createObjectNode().put("error", e.getMessage()).toString());
            runRepository.save(savedRun);
            throw e;
        }
    }

    public List<com.aibusinessengine.evaluation.runtime.EvaluationDatasetDescriptor> datasets() {
        return adapterRegistry.datasets();
    }

    public List<String> capabilities() {
        return adapterRegistry.capabilities();
    }

    public List<EvaluationRunSummary> history() {
        return runRepository.findTop20ByOrderByStartedAtDesc().stream()
                .map(run -> new EvaluationRunSummary(
                        run.getId(), run.getDatasetKey(), run.getCapability(), run.getKnowledgeVersion(), run.getModel(),
                        run.getStatus(), run.getTotalCases(), run.getPassedCases(), run.getFailedCases(), run.getScore(),
                        run.getStatusAccuracy(), run.getMatchAccuracy(), run.getMeanConfidenceOnCorrect(),
                        run.getStartedAt(), run.getFinishedAt()))
                .toList();
    }

    public String reportJson(long id) {
        return runRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Evaluation run not found: " + id))
                .getReportJson();
    }
}
