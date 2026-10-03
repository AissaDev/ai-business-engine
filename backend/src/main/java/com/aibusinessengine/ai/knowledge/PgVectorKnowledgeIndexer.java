package com.aibusinessengine.ai.knowledge;

import com.aibusinessengine.knowledge.service.BusinessKnowledgeBaseService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@Profile("rag")
public class PgVectorKnowledgeIndexer {

    @Bean
    @Order(100)
    ApplicationRunner indexBusinessKnowledge(BusinessKnowledgeBaseService knowledgeBase,
                                              VectorStore vectorStore) {
        return args -> {
            var filters = new FilterExpressionBuilder();
            vectorStore.delete(filters.eq("source", "business_knowledge_base").build());
            var documents = new ArrayList<Document>();
            for (var item : knowledgeBase.currentAll()) {
                Map<String, Object> metadata = new LinkedHashMap<>();
                metadata.put("chunk_id", "kb-item:" + item.getId());
                metadata.put("capability", item.getCapability());
                metadata.put("knowledge_version", item.getKnowledgeVersion());
                metadata.put("knowledge_item_id", item.getId());
                metadata.put("item_type", item.getItemType().name());
                metadata.put("item_key", item.getItemKey());
                metadata.put("title", item.getTitle());
                metadata.put("source", "business_knowledge_base");
                documents.add(new Document(item.getContent(), metadata));
            }
            if (!documents.isEmpty()) {
                vectorStore.add(documents);
            }
        };
    }
}
