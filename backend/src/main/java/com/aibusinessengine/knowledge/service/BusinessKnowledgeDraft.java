package com.aibusinessengine.knowledge.service;

import java.util.List;
import java.util.Map;

public record BusinessKnowledgeDraft(
        String capability,
        String domain,
        String purpose,
        List<String> algorithm,
        List<String> matchingPriority,
        List<String> rules,
        List<String> exceptions,
        List<String> constraints,
        List<Example> examples,
        List<String> expertGuidance,
        Map<String, Object> notes
) {
    public record Example(String name, String input, String expectedDecision, String rationale) {}
}
