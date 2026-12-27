package com.aibusinessengine;

import com.aibusinessengine.knowledge.graph.KnowledgeGraphController;
import com.aibusinessengine.knowledge.graph.KnowledgeGraphService;
import com.aibusinessengine.knowledge.web.KnowledgeVersionController;
import com.aibusinessengine.knowledge.service.KnowledgeVersionService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class KnowledgeWriteGuardTest {

    @Test
    void knowledgeIntakeIsForbiddenByDefault() {
        var controller = new KnowledgeVersionController(mock(KnowledgeVersionService.class), false);
        var file = new MockMultipartFile("file", "rules.md", "text/markdown", "rules".getBytes());

        var error = assertThrows(ResponseStatusException.class,
                () -> controller.intake(file, "sample", "general", "1.0.0", "alice"));

        assertEquals(403, error.getStatusCode().value());
    }

    @Test
    void knowledgeReviewIsForbiddenByDefault() {
        var controller = new KnowledgeVersionController(mock(KnowledgeVersionService.class), false);

        var error = assertThrows(ResponseStatusException.class,
                () -> controller.review(1L, new KnowledgeVersionController.ReviewRequest("review")));

        assertEquals(403, error.getStatusCode().value());
    }

    @Test
    void knowledgePublishIsForbiddenByDefault() {
        var controller = new KnowledgeVersionController(mock(KnowledgeVersionService.class), false);

        var error = assertThrows(ResponseStatusException.class, () -> controller.publish(1L));

        assertEquals(403, error.getStatusCode().value());
    }

    @Test
    void knowledgeGraphMutationIsForbiddenByDefault() {
        var controller = new KnowledgeGraphController(mock(KnowledgeGraphService.class), false);
        var request = new KnowledgeGraphController.AddEdgeRequest("a", "b", null, "dependency");

        var error = assertThrows(ResponseStatusException.class, () -> controller.addDependency(request));

        assertEquals(403, error.getStatusCode().value());
    }
}
