package com.aibusinessengine.knowledge.web;

import com.aibusinessengine.knowledge.service.BusinessKnowledgeBaseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/knowledge/base")
public class KnowledgeBaseController {
    private final BusinessKnowledgeBaseService knowledgeBase;

    public KnowledgeBaseController(BusinessKnowledgeBaseService knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    @GetMapping("/{capability}")
    public BusinessKnowledgeBaseService.KnowledgeBaseResponse current(@PathVariable String capability) {
        return knowledgeBase.response(capability);
    }
}
