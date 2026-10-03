package com.aibusinessengine.knowledge.graph;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/knowledge/graph")
public class KnowledgeGraphController {
    private final KnowledgeGraphService service;

    public KnowledgeGraphController(KnowledgeGraphService service) {
        this.service = service;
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
        return service.addDependency(request.fromNode(), request.toNode(), request.relation(), request.rationale());
    }

    public record AddEdgeRequest(@NotBlank String fromNode,
                                  @NotBlank String toNode,
                                  @NotNull KnowledgeGraphRelation relation,
                                  String rationale) {}
}
