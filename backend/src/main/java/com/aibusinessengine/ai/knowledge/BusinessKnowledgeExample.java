package com.aibusinessengine.ai.knowledge;

public record BusinessKnowledgeExample(
        String name,
        String input,
        String expectedDecision,
        String rationale
) {}
