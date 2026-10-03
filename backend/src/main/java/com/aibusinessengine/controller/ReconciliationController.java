package com.aibusinessengine.controller;

import com.aibusinessengine.ai.AiReconciliationResult;
import com.aibusinessengine.reconciliation.ReconciliationRequest;
import com.aibusinessengine.reconciliation.ReconciliationService;
import com.aibusinessengine.reconciliation.ReconciliationWorkspaceResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reconciliation")
public class ReconciliationController {
    private final ReconciliationService service;

    public ReconciliationController(ReconciliationService service) {
        this.service = service;
    }

    @GetMapping("/workspace")
    public ReconciliationWorkspaceResponse workspace() {
        return service.workspace();
    }

    @PostMapping("/execute")
    public ResponseEntity<AiReconciliationResult> execute(@Valid @RequestBody ReconciliationRequest request) {
        return ResponseEntity.ok(service.execute(request));
    }
}
