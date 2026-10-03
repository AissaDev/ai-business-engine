package com.aibusinessengine.knowledge.graph;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KnowledgeGraphNodeRepository extends JpaRepository<KnowledgeGraphNodeEntity, Long> {
    Optional<KnowledgeGraphNodeEntity> findByNaturalKey(String naturalKey);
    List<KnowledgeGraphNodeEntity> findByCapabilityOrderByNodeTypeAscIdAsc(String capability);
}
