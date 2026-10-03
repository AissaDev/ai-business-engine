package com.aibusinessengine.knowledge.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "business_knowledge_versions", indexes = {
        @Index(name = "idx_bkv_capability_status", columnList = "capability,status"),
        @Index(name = "idx_bkv_capability_version", columnList = "capability,version")
})
public class BusinessKnowledgeVersionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String capability;

    @Column(nullable = false, length = 120)
    private String domain;

    @Column(nullable = false, length = 64)
    private String version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KnowledgeLifecycleStatus status;

    @Column(nullable = false, length = 255)
    private String sourceName;

    @Column(nullable = false, length = 80)
    private String sourceType;

    @Column(nullable = false, length = 64)
    private String checksumSha256;

    @Lob
    @Column(nullable = false)
    private String sourceContent;

    @Lob
    @Column(nullable = false)
    private String knowledgeJson;

    @Column(length = 120)
    private String author;

    @Column(length = 2000)
    private String reviewNotes;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant reviewedAt;
    private Instant publishedAt;

    protected BusinessKnowledgeVersionEntity() {}

    public static BusinessKnowledgeVersionEntity draft(String capability, String domain, String version,
                                                        String sourceName, String sourceType,
                                                        String checksumSha256, String sourceContent,
                                                        String knowledgeJson, String author) {
        var entity = new BusinessKnowledgeVersionEntity();
        entity.capability = capability;
        entity.domain = domain;
        entity.version = version;
        entity.status = KnowledgeLifecycleStatus.DRAFT;
        entity.sourceName = sourceName;
        entity.sourceType = sourceType;
        entity.checksumSha256 = checksumSha256;
        entity.sourceContent = sourceContent;
        entity.knowledgeJson = knowledgeJson;
        entity.author = author;
        entity.createdAt = Instant.now();
        return entity;
    }

    public void markReviewed(String notes) {
        this.status = KnowledgeLifecycleStatus.REVIEWED;
        this.reviewNotes = notes;
        this.reviewedAt = Instant.now();
    }

    public void publish() {
        this.status = KnowledgeLifecycleStatus.PUBLISHED;
        this.publishedAt = Instant.now();
    }

    public void supersede() {
        this.status = KnowledgeLifecycleStatus.SUPERSEDED;
    }

    public Long getId() { return id; }
    public String getCapability() { return capability; }
    public String getDomain() { return domain; }
    public String getVersion() { return version; }
    public KnowledgeLifecycleStatus getStatus() { return status; }
    public String getSourceName() { return sourceName; }
    public String getSourceType() { return sourceType; }
    public String getChecksumSha256() { return checksumSha256; }
    public String getSourceContent() { return sourceContent; }
    public String getKnowledgeJson() { return knowledgeJson; }
    public String getAuthor() { return author; }
    public String getReviewNotes() { return reviewNotes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReviewedAt() { return reviewedAt; }
    public Instant getPublishedAt() { return publishedAt; }
}
