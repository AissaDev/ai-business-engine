package com.aibusinessengine.knowledge.repository;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeItemEntity;
import com.aibusinessengine.knowledge.domain.KnowledgeLifecycleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessKnowledgeItemRepository extends JpaRepository<BusinessKnowledgeItemEntity, Long> {
    List<BusinessKnowledgeItemEntity> findByCapabilityAndStatusOrderByItemTypeAscIdAsc(
            String capability, KnowledgeLifecycleStatus status);

    List<BusinessKnowledgeItemEntity> findByCapabilityAndStatus(
            String capability, KnowledgeLifecycleStatus status);

    List<BusinessKnowledgeItemEntity> findByStatusOrderByCapabilityAscItemTypeAscIdAsc(
            KnowledgeLifecycleStatus status);

    List<BusinessKnowledgeItemEntity> findBySourceVersionId(Long sourceVersionId);
}
