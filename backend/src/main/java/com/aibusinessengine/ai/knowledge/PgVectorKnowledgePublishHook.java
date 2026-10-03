package com.aibusinessengine.ai.knowledge;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeItemEntity;
import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.service.BusinessKnowledgeBaseService;
import com.aibusinessengine.knowledge.service.KnowledgePublishHook;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Profile("rag")
@Order(20)
public class PgVectorKnowledgePublishHook implements KnowledgePublishHook {
    private final VectorStore vectorStore;
    private final BusinessKnowledgeBaseService knowledgeBase;

    public PgVectorKnowledgePublishHook(VectorStore vectorStore,
                                        BusinessKnowledgeBaseService knowledgeBase) {
        this.vectorStore = vectorStore;
        this.knowledgeBase = knowledgeBase;
    }

    @Override
    public void onPublished(BusinessKnowledgeVersionEntity version) {
        var filters = new FilterExpressionBuilder();
        vectorStore.delete(filters.eq("capability", version.getCapability()).build());

        var documents = new ArrayList<Document>();
        for (BusinessKnowledgeItemEntity item : knowledgeBase.current(version.getCapability())) {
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
    }
}
