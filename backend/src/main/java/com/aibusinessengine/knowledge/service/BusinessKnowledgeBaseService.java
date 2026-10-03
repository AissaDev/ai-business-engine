package com.aibusinessengine.knowledge.service;

import com.aibusinessengine.ai.knowledge.BusinessKnowledgeDocument;
import com.aibusinessengine.knowledge.domain.BusinessKnowledgeItemEntity;
import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.domain.KnowledgeItemType;
import com.aibusinessengine.knowledge.domain.KnowledgeLifecycleStatus;
import com.aibusinessengine.knowledge.repository.BusinessKnowledgeItemRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
public class BusinessKnowledgeBaseService {
    private final BusinessKnowledgeItemRepository itemRepository;
    private final ObjectMapper objectMapper;

    public BusinessKnowledgeBaseService(BusinessKnowledgeItemRepository itemRepository,
                                        ObjectMapper objectMapper) {
        this.itemRepository = itemRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<BusinessKnowledgeItemEntity> publishSnapshot(BusinessKnowledgeVersionEntity version) {
        var knowledge = parse(version.getKnowledgeJson());
        itemRepository.findByCapabilityAndStatus(version.getCapability(), KnowledgeLifecycleStatus.PUBLISHED)
                .forEach(BusinessKnowledgeItemEntity::supersede);
        itemRepository.flush();

        var items = new ArrayList<BusinessKnowledgeItemEntity>();
        add(items, version, KnowledgeItemType.PURPOSE, "purpose", "Purpose", knowledge.purpose());
        addLines(items, version, KnowledgeItemType.ALGORITHM, "algorithm", "Business algorithm", knowledge.algorithm());
        addLines(items, version, KnowledgeItemType.MATCHING_PRIORITY, "matching-priority", "Matching priorities", knowledge.matchingPriority());
        addLines(items, version, KnowledgeItemType.RULE, "rule", "Business rule", knowledge.rules());
        addLines(items, version, KnowledgeItemType.EXCEPTION, "exception", "Business exception", knowledge.exceptions());
        addLines(items, version, KnowledgeItemType.CONSTRAINT, "constraint", "Execution constraint", knowledge.constraints());
        for (int i = 0; i < knowledge.examples().size(); i++) {
            var example = knowledge.examples().get(i);
            add(items, version, KnowledgeItemType.EXAMPLE, "example-" + (i + 1), example.name(),
                    "Input: " + example.input() + "\nExpected: " + example.expectedDecision() + "\nRationale: " + example.rationale());
        }
        addLines(items, version, KnowledgeItemType.EXPERT_GUIDANCE, "expert-guidance", "Expert guidance", knowledge.expertGuidance());
        return itemRepository.saveAll(items);
    }

    public List<BusinessKnowledgeItemEntity> current(String capability) {
        return itemRepository.findByCapabilityAndStatusOrderByItemTypeAscIdAsc(
                capability, KnowledgeLifecycleStatus.PUBLISHED);
    }

    public List<BusinessKnowledgeItemEntity> currentAll() {
        return itemRepository.findByStatusOrderByCapabilityAscItemTypeAscIdAsc(KnowledgeLifecycleStatus.PUBLISHED);
    }

    public KnowledgeBaseResponse response(String capability) {
        var items = current(capability);
        return new KnowledgeBaseResponse(capability, items.stream().map(KnowledgeBaseItemResponse::from).toList(), Instant.now());
    }

    private void addLines(List<BusinessKnowledgeItemEntity> items,
                          BusinessKnowledgeVersionEntity version,
                          KnowledgeItemType type,
                          String prefix,
                          String title,
                          List<String> values) {
        if (values == null) return;
        for (int i = 0; i < values.size(); i++) {
            add(items, version, type, prefix + "-" + (i + 1), title + " #" + (i + 1), values.get(i));
        }
    }

    private void add(List<BusinessKnowledgeItemEntity> items,
                     BusinessKnowledgeVersionEntity version,
                     KnowledgeItemType type,
                     String itemKey,
                     String title,
                     String content) {
        var normalized = content == null ? "" : content.trim();
        items.add(BusinessKnowledgeItemEntity.published(
                version.getCapability(), version.getDomain(), type,
                itemKey, title, normalized, sha256(normalized), version.getId(), version.getVersion()));
    }

    private BusinessKnowledgeDocument parse(String json) {
        try {
            return objectMapper.readValue(json, BusinessKnowledgeDocument.class);
        } catch (Exception e) {
            throw new IllegalStateException("Published knowledge JSON cannot be parsed", e);
        }
    }

    private static String sha256(String source) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute knowledge item checksum", e);
        }
    }

    public record KnowledgeBaseResponse(String capability, List<KnowledgeBaseItemResponse> items, Instant generatedAt) {}

    public record KnowledgeBaseItemResponse(
            long id,
            String capability,
            String domain,
            String itemType,
            String itemKey,
            String title,
            String content,
            String contentSha256,
            String knowledgeVersion,
            long sourceVersionId,
            Instant publishedAt
    ) {
        static KnowledgeBaseItemResponse from(BusinessKnowledgeItemEntity entity) {
            return new KnowledgeBaseItemResponse(
                    entity.getId(), entity.getCapability(), entity.getDomain(), entity.getItemType().name(),
                    entity.getItemKey(), entity.getTitle(), entity.getContent(), entity.getContentSha256(),
                    entity.getKnowledgeVersion(), entity.getSourceVersionId(), entity.getPublishedAt());
        }
    }
}
