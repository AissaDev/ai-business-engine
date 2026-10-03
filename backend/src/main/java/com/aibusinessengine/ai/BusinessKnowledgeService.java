package com.aibusinessengine.ai;

import com.aibusinessengine.ai.knowledge.BusinessKnowledgeDocument;
import com.aibusinessengine.knowledge.domain.KnowledgeLifecycleStatus;
import com.aibusinessengine.knowledge.repository.BusinessKnowledgeVersionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Resolves the currently published business knowledge first, with a classpath seed as fallback.
 * This keeps local development bootable before the Knowledge Studio has imported anything.
 */
@Service
public class BusinessKnowledgeService {
    private final Resource knowledgeFile;
    private final ObjectMapper objectMapper;
    private final BusinessKnowledgeVersionRepository repository;

    public BusinessKnowledgeService(@Value("${app.ai.knowledge-file}") Resource knowledgeFile,
                                    ObjectMapper objectMapper,
                                    BusinessKnowledgeVersionRepository repository) {
        this.knowledgeFile = knowledgeFile;
        this.objectMapper = objectMapper;
        this.repository = repository;
    }

    public BusinessKnowledgeDocument loadPublished(String capability) {
        var published = repository.findFirstByCapabilityAndStatusOrderByPublishedAtDesc(
                capability, KnowledgeLifecycleStatus.PUBLISHED);
        if (published.isPresent()) {
            try {
                return objectMapper.readValue(published.get().getKnowledgeJson(), BusinessKnowledgeDocument.class);
            } catch (IOException e) {
                throw new IllegalStateException("Published business knowledge cannot be parsed for " + capability, e);
            }
        }

        return loadSeedKnowledge();
    }

    public BusinessKnowledgeDocument loadReconciliationKnowledge() {
        return loadPublished("build_bank_reconciliation");
    }

    private BusinessKnowledgeDocument loadSeedKnowledge() {
        try (var inputStream = knowledgeFile.getInputStream()) {
            return objectMapper.readValue(inputStream, BusinessKnowledgeDocument.class);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load business knowledge", e);
        }
    }
}
