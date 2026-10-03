package com.aibusinessengine.knowledge.graph;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KnowledgeGraphEdgeRepository extends JpaRepository<KnowledgeGraphEdgeEntity, Long> {
    List<KnowledgeGraphEdgeEntity> findByFromNodeId(Long fromNodeId);
    List<KnowledgeGraphEdgeEntity> findByToNodeId(Long toNodeId);
    Optional<KnowledgeGraphEdgeEntity> findByFromNodeIdAndToNodeIdAndRelation(Long fromNodeId, Long toNodeId, KnowledgeGraphRelation relation);
    List<KnowledgeGraphEdgeEntity> findByFromNodeIdOrToNodeId(Long fromNodeId, Long toNodeId);
}
