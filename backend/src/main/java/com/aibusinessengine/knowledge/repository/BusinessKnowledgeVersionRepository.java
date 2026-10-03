package com.aibusinessengine.knowledge.repository;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.domain.KnowledgeLifecycleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusinessKnowledgeVersionRepository extends JpaRepository<BusinessKnowledgeVersionEntity, Long> {
    List<BusinessKnowledgeVersionEntity> findByCapabilityOrderByCreatedAtDesc(String capability);
    List<BusinessKnowledgeVersionEntity> findAllByOrderByCreatedAtDesc();
    Optional<BusinessKnowledgeVersionEntity> findFirstByCapabilityAndStatusOrderByPublishedAtDesc(
            String capability, KnowledgeLifecycleStatus status);
}
