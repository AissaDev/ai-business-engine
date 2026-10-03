package com.aibusinessengine.capability;

public record BusinessCapabilityDefinition(
        String name,
        String domain,
        String description,
        String knowledgeVersion,
        String executionMode,
        String parameters,
        String examples
) {}
