package com.aibusinessengine.knowledge.service;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;

public interface KnowledgePublishHook {
    void onPublished(BusinessKnowledgeVersionEntity version);
}
