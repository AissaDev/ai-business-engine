package com.aibusinessengine.config;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.repository.BusinessKnowledgeVersionRepository;
import com.aibusinessengine.knowledge.service.BusinessKnowledgeBaseService;
import com.aibusinessengine.knowledge.service.KnowledgePublishHook;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

@Component
@Order(10)
public class KnowledgeBaseBootstrap implements ApplicationRunner {
    private final BusinessKnowledgeVersionRepository versionRepository;
    private final BusinessKnowledgeBaseService knowledgeBase;
    private final List<KnowledgePublishHook> publishHooks;
    private final ObjectMapper objectMapper;
    private final Resource seedResource;

    public KnowledgeBaseBootstrap(BusinessKnowledgeVersionRepository versionRepository,
                                  BusinessKnowledgeBaseService knowledgeBase,
                                  List<KnowledgePublishHook> publishHooks,
                                  ObjectMapper objectMapper,
                                  @Value("${app.ai.knowledge-file}") Resource seedResource) {
        this.versionRepository = versionRepository;
        this.knowledgeBase = knowledgeBase;
        this.publishHooks = publishHooks == null ? List.of() : publishHooks;
        this.objectMapper = objectMapper;
        this.seedResource = seedResource;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (versionRepository.count() > 0) {
            return;
        }

        var source = new String(seedResource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        var knowledge = objectMapper.readTree(source);
        var capability = knowledge.path("capability").asText();
        var domain = knowledge.path("domain").asText("general");
        var version = knowledge.path("version").asText("1.0.0");

        var entity = BusinessKnowledgeVersionEntity.draft(
                capability,
                domain,
                version,
                "bootstrap-business-knowledge.json",
                "json",
                sha256(source),
                source,
                objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(knowledge),
                "system-bootstrap");
        entity.markReviewed("Initial validated product seed.");
        entity.publish();
        var saved = versionRepository.save(entity);

        knowledgeBase.publishSnapshot(saved);
        // Publish hooks may include vector indexing in the RAG profile. The startup
        // vector runner also rebuilds the current KB snapshot, so duplicate indexing
        // is avoided by its capability/source cleanup.
        publishHooks.stream()
                .filter(hook -> !hook.getClass().getName().contains("BusinessKnowledgeBasePublishHook"))
                .forEach(hook -> hook.onPublished(saved));
    }

    private static String sha256(String source) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to calculate seed checksum", e);
        }
    }
}
