package com.aibusinessengine.capability;

import java.util.List;

public record CapabilityExecutionResult(
        String executionId,
        String capability,
        String summary,
        Object payload,
        List<String> knowledgeSources,
        String knowledgeVersion,
        String model
) {
    public CapabilityExecutionResult(String executionId, String capability, String summary, Object payload, List<String> knowledgeSources) {
        this(executionId, capability, summary, payload, knowledgeSources, null, null);
    }

    public CapabilityExecutionResult(String executionId, String capability, String summary, Object payload, List<String> knowledgeSources, String knowledgeVersion) {
        this(executionId, capability, summary, payload, knowledgeSources, knowledgeVersion, null);
    }

    public CapabilityExecutionResult {
        knowledgeSources = knowledgeSources == null ? List.of() : List.copyOf(knowledgeSources);
    }
}
