package com.aibusinessengine.controller;

import com.aibusinessengine.ai.knowledge.BusinessKnowledgeRetriever;
import com.aibusinessengine.capability.BusinessCapabilityDefinition;
import com.aibusinessengine.capability.BusinessCapabilityRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/knowledge")
public class KnowledgeController {
    private final BusinessKnowledgeRetriever retriever;
    private final BusinessCapabilityRegistry capabilityRegistry;

    public KnowledgeController(BusinessKnowledgeRetriever retriever,
                               BusinessCapabilityRegistry capabilityRegistry) {
        this.retriever = retriever;
        this.capabilityRegistry = capabilityRegistry;
    }

    @GetMapping("/capabilities")
    public List<BusinessCapabilityDefinition> capabilities() {
        return capabilityRegistry.list();
    }

    @GetMapping("/capabilities/{capability}/search")
    public KnowledgeSearchResponse search(@PathVariable String capability,
                                          @RequestParam(defaultValue = "bank reconciliation algorithm") String q) {
        var context = retriever.retrieve(capability, q);
        return new KnowledgeSearchResponse(
                context.capability(),
                context.version(),
                context.chunks().stream()
                        .map(chunk -> new KnowledgeSource(
                                chunk.chunkId(), chunk.section(), chunk.title(), chunk.content(), chunk.source()))
                        .toList());
    }

    public record KnowledgeSearchResponse(
            String capability,
            String version,
            List<KnowledgeSource> sources
    ) {}

    public record KnowledgeSource(
            String id,
            String section,
            String title,
            String content,
            String source
    ) {}
}
