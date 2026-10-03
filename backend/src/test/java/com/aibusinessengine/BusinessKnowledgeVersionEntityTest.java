package com.aibusinessengine;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.domain.KnowledgeLifecycleStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessKnowledgeVersionEntityTest {

    @Test
    void knowledgeLifecycleMovesFromDraftToReviewedToPublished() {
        var entity = BusinessKnowledgeVersionEntity.draft(
                "build_bank_reconciliation",
                "finance",
                "1.1.0",
                "spec.md",
                "md",
                "sha",
                "source",
                "{}",
                "expert");

        assertThat(entity.getStatus()).isEqualTo(KnowledgeLifecycleStatus.DRAFT);

        entity.markReviewed("validated by expert");
        assertThat(entity.getStatus()).isEqualTo(KnowledgeLifecycleStatus.REVIEWED);
        assertThat(entity.getReviewedAt()).isNotNull();

        entity.publish();
        assertThat(entity.getStatus()).isEqualTo(KnowledgeLifecycleStatus.PUBLISHED);
        assertThat(entity.getPublishedAt()).isNotNull();
    }
}
