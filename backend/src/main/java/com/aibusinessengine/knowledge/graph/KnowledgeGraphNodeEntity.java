package com.aibusinessengine.knowledge.graph;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "knowledge_graph_nodes", indexes = {
        @Index(name = "idx_kgn_capability", columnList = "capability"),
        @Index(name = "idx_kgn_type", columnList = "node_type"),
        @Index(name = "idx_kgn_reference", columnList = "reference_id")
}, uniqueConstraints = @UniqueConstraint(name = "uk_kgn_natural_key", columnNames = "natural_key"))
public class KnowledgeGraphNodeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "natural_key", nullable = false, length = 500)
    private String naturalKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", nullable = false, length = 40)
    private KnowledgeGraphNodeType nodeType;

    @Column(nullable = false, length = 500)
    private String label;

    @Column(length = 120)
    private String capability;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(length = 120)
    private String knowledgeVersion;

    @Column(nullable = false)
    private Instant createdAt;

    protected KnowledgeGraphNodeEntity() {}

    private KnowledgeGraphNodeEntity(String naturalKey, KnowledgeGraphNodeType nodeType, String label,
                                     String capability, Long referenceId, String knowledgeVersion) {
        this.naturalKey = naturalKey;
        this.nodeType = nodeType;
        this.label = label;
        this.capability = capability;
        this.referenceId = referenceId;
        this.knowledgeVersion = knowledgeVersion;
        this.createdAt = Instant.now();
    }

    public static KnowledgeGraphNodeEntity of(String naturalKey, KnowledgeGraphNodeType type, String label,
                                               String capability, Long referenceId, String knowledgeVersion) {
        return new KnowledgeGraphNodeEntity(naturalKey, type, label, capability, referenceId, knowledgeVersion);
    }

    public Long getId() { return id; }
    public String getNaturalKey() { return naturalKey; }
    public KnowledgeGraphNodeType getNodeType() { return nodeType; }
    public String getLabel() { return label; }
    public String getCapability() { return capability; }
    public Long getReferenceId() { return referenceId; }
    public String getKnowledgeVersion() { return knowledgeVersion; }
    public Instant getCreatedAt() { return createdAt; }
}
