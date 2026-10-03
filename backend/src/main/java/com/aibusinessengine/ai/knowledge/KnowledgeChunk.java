package com.aibusinessengine.ai.knowledge;

public record KnowledgeChunk(
        String chunkId,
        String capability,
        String version,
        String section,
        String title,
        String content,
        String source
) {}
