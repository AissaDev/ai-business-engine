package com.aibusinessengine.ai.knowledge;

import java.util.List;

public record BusinessKnowledgeDocument(
        String capability,
        String version,
        String domain,
        String purpose,
        List<String> algorithm,
        List<String> matchingPriority,
        List<String> rules,
        List<String> exceptions,
        List<String> constraints,
        List<BusinessKnowledgeExample> examples,
        List<String> expertGuidance
) {}
