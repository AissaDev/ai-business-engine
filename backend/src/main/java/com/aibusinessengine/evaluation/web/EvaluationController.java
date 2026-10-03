package com.aibusinessengine.evaluation.web;

import com.aibusinessengine.evaluation.domain.EvaluationReport;
import com.aibusinessengine.evaluation.service.EvaluationEngine;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/evaluations")
public class EvaluationController {
    private final EvaluationEngine evaluationEngine;

    public EvaluationController(EvaluationEngine evaluationEngine) {
        this.evaluationEngine = evaluationEngine;
    }

    @GetMapping("/datasets")
    public Object datasets() {
        return evaluationEngine.datasets();
    }

    @GetMapping("/capabilities")
    public Object capabilities() {
        return evaluationEngine.capabilities();
    }

    @PostMapping("/run")
    public EvaluationReport run(@RequestParam(defaultValue = "bank-reconciliation-v1") String dataset) {
        return evaluationEngine.run(dataset);
    }

    @GetMapping("/runs")
    public Object history() {
        return evaluationEngine.history();
    }

    @GetMapping(value = "/runs/{id}/report", produces = MediaType.APPLICATION_JSON_VALUE)
    public String report(@PathVariable long id) {
        return evaluationEngine.reportJson(id);
    }
}
