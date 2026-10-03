package com.aibusinessengine.knowledge.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "business_knowledge_items", indexes = {
        @Index(name = "idx_bki_capability_status", columnList = "capability,status"),
        @Index(name = "idx_bki_capability_type", columnList = "capability,item_type"),
        @Index(name = "idx_bki_source_version", columnList = "source_version_id")
})
public class BusinessKnowledgeItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String capability;

    @Column(nullable = false, length = 120)
    private String domain;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 40)
    private KnowledgeItemType itemType;

    @Column(nullable = false, length = 255)
    private String itemKey;

    @Column(nullable = false, length = 255)
    private String title;

    @Lob
    @Column(nullable = false)
    private String content;

    @Column(nullable = false, length = 64)
    private String contentSha256;

    @Column(nullable = false)
    private Long sourceVersionId;

    @Column(nullable = false, length = 64)
    private String knowledgeVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KnowledgeLifecycleStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant publishedAt;
    private Instant supersededAt;

    protected BusinessKnowledgeItemEntity() {}

    public static BusinessKnowledgeItemEntity published(String capability,
                                                         String domain,
                                                         KnowledgeItemType itemType,
                                                         String itemKey,
                                                         String title,
                                                         String content,
                                                         String contentSha256,
                                                         Long sourceVersionId,
                                                         String knowledgeVersion) {
        var entity = new BusinessKnowledgeItemEntity();
        entity.capability = capability;
        entity.domain = domain;
        entity.itemType = itemType;
        entity.itemKey = itemKey;
        entity.title = title;
        entity.content = content;
        entity.contentSha256 = contentSha256;
        entity.sourceVersionId = sourceVersionId;
        entity.knowledgeVersion = knowledgeVersion;
        entity.status = KnowledgeLifecycleStatus.PUBLISHED;
        entity.createdAt = Instant.now();
        entity.publishedAt = Instant.now();
        return entity;
    }

    public void supersede() {
        this.status = KnowledgeLifecycleStatus.SUPERSEDED;
        this.supersededAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getCapability() { return capability; }
    public String getDomain() { return domain; }
    public KnowledgeItemType getItemType() { return itemType; }
    public String getItemKey() { return itemKey; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getContentSha256() { return contentSha256; }
    public Long getSourceVersionId() { return sourceVersionId; }
    public String getKnowledgeVersion() { return knowledgeVersion; }
    public KnowledgeLifecycleStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
    public Instant getSupersededAt() { return supersededAt; }
}
