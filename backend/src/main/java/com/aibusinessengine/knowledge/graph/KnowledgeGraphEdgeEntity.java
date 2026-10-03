package com.aibusinessengine.knowledge.graph;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "knowledge_graph_edges", indexes = {
        @Index(name = "idx_kge_from", columnList = "from_node_id"),
        @Index(name = "idx_kge_to", columnList = "to_node_id")
}, uniqueConstraints = @UniqueConstraint(name = "uk_kge_edge", columnNames = {"from_node_id", "to_node_id", "relation"}))
public class KnowledgeGraphEdgeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "from_node_id", nullable = false)
    private Long fromNodeId;

    @Column(name = "to_node_id", nullable = false)
    private Long toNodeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private KnowledgeGraphRelation relation;

    @Column(length = 1000)
    private String rationale;

    @Column(nullable = false)
    private Instant createdAt;

    protected KnowledgeGraphEdgeEntity() {}

    private KnowledgeGraphEdgeEntity(Long fromNodeId, Long toNodeId, KnowledgeGraphRelation relation, String rationale) {
        this.fromNodeId = fromNodeId;
        this.toNodeId = toNodeId;
        this.relation = relation;
        this.rationale = rationale;
        this.createdAt = Instant.now();
    }

    public static KnowledgeGraphEdgeEntity of(Long fromNodeId, Long toNodeId, KnowledgeGraphRelation relation, String rationale) {
        return new KnowledgeGraphEdgeEntity(fromNodeId, toNodeId, relation, rationale);
    }

    public Long getId() { return id; }
    public Long getFromNodeId() { return fromNodeId; }
    public Long getToNodeId() { return toNodeId; }
    public KnowledgeGraphRelation getRelation() { return relation; }
    public String getRationale() { return rationale; }
    public Instant getCreatedAt() { return createdAt; }
}
