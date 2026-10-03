package com.aibusinessengine.safeexecution;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/safe-executions")
public class SafeExecutionController {
    private final SafeExecutionService service;

    public SafeExecutionController(SafeExecutionService service) {
        this.service = service;
    }

    @PostMapping("/plan")
    public SafeExecutionService.SafeExecutionPlanResponse plan(@Valid @RequestBody SafeExecutionRequest request) {
        return service.plan(request);
    }

    @PostMapping("/{id}/approve")
    public SafeExecutionService.SafeExecutionPlanResponse approve(
            @PathVariable long id,
            @RequestParam String actor,
            @RequestBody(required = false) List<String> roles) {
        return service.approve(id, actor, roles == null ? List.of() : roles);
    }

    @PostMapping("/{id}/reject")
    public SafeExecutionService.SafeExecutionPlanResponse reject(
            @PathVariable long id,
            @RequestParam String actor,
            @RequestParam(required = false) String reason,
            @RequestBody(required = false) List<String> roles) {
        return service.reject(id, actor, reason, roles == null ? List.of() : roles);
    }

    @PostMapping("/{id}/execute")
    public SafeExecutionService.SafeExecutionPlanResponse execute(
            @PathVariable long id,
            @RequestParam String actor,
            @RequestBody(required = false) List<String> roles) {
        return service.execute(id, actor, roles == null ? List.of() : roles);
    }

    @GetMapping
    public List<SafeExecutionService.SafeExecutionPlanResponse> recent() {
        return service.recent();
    }

    @GetMapping("/{id}")
    public SafeExecutionService.SafeExecutionPlanResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/audit")
    public List<SafeExecutionService.SafeExecutionAuditResponse> audit(@PathVariable long id) {
        return service.audit(id);
    }
}
