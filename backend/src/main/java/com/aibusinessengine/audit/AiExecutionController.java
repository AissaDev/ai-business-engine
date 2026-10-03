package com.aibusinessengine.audit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai/executions")
public class AiExecutionController {
    private final AiExecutionLogService service;

    public AiExecutionController(AiExecutionLogService service) {
        this.service = service;
    }

    @GetMapping
    public List<AiExecutionLog> recent() {
        return service.recent();
    }
}
