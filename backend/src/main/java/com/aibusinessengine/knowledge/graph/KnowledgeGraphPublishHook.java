package com.aibusinessengine.knowledge.graph;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.service.KnowledgePublishHook;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class KnowledgeGraphPublishHook implements KnowledgePublishHook {
    private final KnowledgeGraphService graphService;

    public KnowledgeGraphPublishHook(KnowledgeGraphService graphService) {
        this.graphService = graphService;
    }

    @Override
    public void onPublished(BusinessKnowledgeVersionEntity version) {
        graphService.syncPublishedVersion(version);
    }
}
