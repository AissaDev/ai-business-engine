package com.aibusinessengine.knowledge.graph;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/knowledge/graph")
public class KnowledgeGraphController {
    private final KnowledgeGraphService service;
    private final boolean writesEnabled;

    public KnowledgeGraphController(KnowledgeGraphService service,
                                    @Value("${app.knowledge.writes-enabled:false}") boolean writesEnabled) {
        this.service = service;
        this.writesEnabled = writesEnabled;
    }

    @GetMapping("/{capability}")
    public KnowledgeGraphService.GraphSnapshot graph(@PathVariable String capability) {
        return service.graphForCapability(capability);
    }

    @GetMapping("/impact")
    public KnowledgeGraphService.ImpactAnalysis impact(@RequestParam String nodeKey,
                                                        @RequestParam(defaultValue = "4") int depth) {
        return service.impact(nodeKey, depth);
    }

    @PostMapping("/edges")
    public KnowledgeGraphService.GraphEdgeResponse addDependency(@Valid @RequestBody AddEdgeRequest request) {
        if (!writesEnabled) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Knowledge graph writes are disabled until authenticated server-side authorization is configured");
        }
        return service.addDependency(request.fromNode(), request.toNode(), request.relation(), request.rationale());
    }

    public record AddEdgeRequest(@NotBlank String fromNode,
                                  @NotBlank String toNode,
                                  @NotNull KnowledgeGraphRelation relation,
                                  String rationale) {}
}
