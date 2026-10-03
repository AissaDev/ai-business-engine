package com.aibusinessengine.capability;

import com.aibusinessengine.ai.knowledge.BusinessKnowledgeRetriever;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SearchBusinessKnowledgeCapability implements BusinessCapabilityHandler {
    private final BusinessKnowledgeRetriever retriever;

    public SearchBusinessKnowledgeCapability(BusinessKnowledgeRetriever retriever) {
        this.retriever = retriever;
    }

    @Override
    public String capabilityName() {
        return "search_business_knowledge";
    }

    @Override
    public CapabilityExecutionResult execute(Map<String, String> parameters) {
        var query = parameters.getOrDefault("query", "business rules and algorithm").trim();
        if (query.isBlank()) {
            throw new IllegalArgumentException("Parameter 'query' is required for search_business_knowledge");
        }

        var context = retriever.retrieve("build_bank_reconciliation", query);
        var sources = context.chunks().stream()
                .map(chunk -> chunk.section() + ":" + chunk.title())
                .distinct()
                .toList();

        return new CapabilityExecutionResult(
                null,
                capabilityName(),
                "Knowledge retrieved for query: " + query,
                context,
                sources);
    }
}
