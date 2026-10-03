package com.aibusinessengine.ai.knowledge;

import java.util.List;

public record BusinessKnowledgeContext(
        String capability,
        String version,
        List<KnowledgeChunk> chunks
) {
    public BusinessKnowledgeContext {
        chunks = chunks == null ? List.of() : List.copyOf(chunks);
    }

    public String asPromptContext() {
        return chunks.stream()
                .map(chunk -> "[%s | %s]\n%s".formatted(chunk.section(), chunk.title(), chunk.content()))
                .reduce((left, right) -> left + "\n\n" + right)
                .orElse("No business knowledge was retrieved.");
    }
}
