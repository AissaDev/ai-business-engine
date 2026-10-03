package com.aibusinessengine.ai.knowledge;

import com.aibusinessengine.ai.BusinessKnowledgeService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Profile("rag")
public class PgVectorBusinessKnowledgeRetriever implements BusinessKnowledgeRetriever {

    private final VectorStore vectorStore;
    private final BusinessKnowledgeService knowledgeService;

    public PgVectorBusinessKnowledgeRetriever(VectorStore vectorStore,
                                              BusinessKnowledgeService knowledgeService) {
        this.vectorStore = vectorStore;
        this.knowledgeService = knowledgeService;
    }

    @Override
    public BusinessKnowledgeContext retrieve(String capability, String query) {
        var published = knowledgeService.loadPublished(capability);
        var queries = List.of(
                query + " business algorithm ordered calculation rules and constraints",
                query + " business exceptions edge cases and expert guidance",
                query + " business worked examples expected results"
        );

        Map<String, Document> unique = new LinkedHashMap<>();
        for (String retrievalQuery : queries) {
            var request = SearchRequest.builder()
                    .query(retrievalQuery)
                    .topK(5)
                    .similarityThreshold(0.15)
                    .filterExpression("capability == '%s' && knowledge_version == '%s'"
                            .formatted(capability, published.version()))
                    .build();
            for (Document document : vectorStore.similaritySearch(request)) {
                unique.putIfAbsent(
                        String.valueOf(document.getMetadata().getOrDefault("chunk_id", document.getId())),
                        document);
            }
        }

        var chunks = new ArrayList<KnowledgeChunk>();
        for (Document document : unique.values()) {
            var metadata = document.getMetadata();
            chunks.add(new KnowledgeChunk(
                    String.valueOf(metadata.getOrDefault("chunk_id", document.getId())),
                    capability,
                    String.valueOf(metadata.getOrDefault("knowledge_version", published.version())),
                    String.valueOf(metadata.getOrDefault("section", "unknown")),
                    String.valueOf(metadata.getOrDefault("title", "Knowledge")),
                    document.getText(),
                    String.valueOf(metadata.getOrDefault("source", "pgvector"))));
        }

        return new BusinessKnowledgeContext(capability, published.version(), chunks);
    }
}
