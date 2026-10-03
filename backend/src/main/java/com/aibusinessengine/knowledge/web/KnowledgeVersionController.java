package com.aibusinessengine.knowledge.web;

import com.aibusinessengine.knowledge.service.KnowledgeVersionService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/knowledge/versions")
public class KnowledgeVersionController {
    private final KnowledgeVersionService service;

    public KnowledgeVersionController(KnowledgeVersionService service) {
        this.service = service;
    }

    @PostMapping(value = "/intake", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public KnowledgeVersionService.KnowledgeVersionResponse intake(
            @RequestPart("file") MultipartFile file,
            @RequestParam("capability") @NotBlank String capability,
            @RequestParam(value = "domain", defaultValue = "general") String domain,
            @RequestParam("version") String version,
            @RequestParam(value = "author", defaultValue = "local-expert") String author) {
        return service.intake(file, capability, domain, version, author);
    }

    @GetMapping
    public Object list(@RequestParam(required = false) String capability) {
        return service.list(capability);
    }

    @GetMapping("/{id}")
    public KnowledgeVersionService.KnowledgeVersionResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/document")
    public Object document(@PathVariable long id) {
        return service.document(id);
    }

    @PostMapping(value = "/intake-update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public KnowledgeVersionService.KnowledgeVersionResponse intakeUpdate(
            @RequestPart("file") MultipartFile file,
            @RequestParam("capability") @NotBlank String capability,
            @RequestParam(value = "domain", defaultValue = "general") String domain,
            @RequestParam("version") String version,
            @RequestParam(value = "author", defaultValue = "local-expert") String author) {
        return service.intakeUpdate(file, capability, domain, version, author);
    }

    @PostMapping("/{id}/review")
    public Object review(@PathVariable long id,
                         @RequestBody(required = false) ReviewRequest request) {
        var entity = service.review(id, request == null ? null : request.reviewNotes());
        return service.get(entity.getId());
    }

    @PostMapping("/{id}/publish")
    public Object publish(@PathVariable long id) {
        var entity = service.publish(id);
        return service.get(entity.getId());
    }

    public record ReviewRequest(String reviewNotes) {}
}
