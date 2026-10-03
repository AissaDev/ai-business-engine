package com.aibusinessengine.knowledge.service;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class BusinessKnowledgeBasePublishHook implements KnowledgePublishHook {
    private final BusinessKnowledgeBaseService knowledgeBase;

    public BusinessKnowledgeBasePublishHook(BusinessKnowledgeBaseService knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    @Override
    public void onPublished(BusinessKnowledgeVersionEntity version) {
        knowledgeBase.publishSnapshot(version);
    }
}
