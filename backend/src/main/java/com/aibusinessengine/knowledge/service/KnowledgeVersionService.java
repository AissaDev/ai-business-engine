package com.aibusinessengine.knowledge.service;

import com.aibusinessengine.ai.knowledge.BusinessKnowledgeDocument;
import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.domain.KnowledgeLifecycleStatus;
import com.aibusinessengine.knowledge.repository.BusinessKnowledgeVersionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Service
public class KnowledgeVersionService {
    private final BusinessKnowledgeVersionRepository repository;
    private final ObjectMapper objectMapper;
    private final ChatClient knowledgeExtractor;
    private final String model;
    private final List<KnowledgePublishHook> publishHooks;

    public KnowledgeVersionService(BusinessKnowledgeVersionRepository repository,
                                   ObjectMapper objectMapper,
                                   ChatClient.Builder chatClientBuilder,
                                   @Value("${spring.ai.ollama.chat.options.model:qwen3:8b}") String model,
                                   List<KnowledgePublishHook> publishHooks) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.model = model;
        this.publishHooks = publishHooks == null ? List.of() : List.copyOf(publishHooks);
        this.knowledgeExtractor = chatClientBuilder
                .defaultSystem("""
                        You are a business knowledge engineer.
                        Convert source business documentation into a structured, explicit business knowledge draft.
                        Preserve the source intent. Do not invent rules that are not supported by the source.
                        Separate algorithm steps, priorities, rules, constraints, worked examples and expert guidance.
                        When the source is ambiguous, record the ambiguity in notes instead of inventing an answer.
                        Return only the requested structured object.
                        """)
                .build();
    }

    public KnowledgeVersionResponse intakeUpdate(MultipartFile file,
                                                 String capability,
                                                 String domain,
                                                 String version,
                                                 String author) {
        var current = repository.findFirstByCapabilityAndStatusOrderByPublishedAtDesc(
                capability, KnowledgeLifecycleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalArgumentException("No published knowledge exists for capability: " + capability));

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A non-empty incremental knowledge source file is required");
        }
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("version is required for an incremental update");
        }

        final String source;
        try {
            source = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read incremental knowledge source", e);
        }

        BusinessKnowledgeDocument existing;
        try {
            existing = objectMapper.readValue(current.getKnowledgeJson(), BusinessKnowledgeDocument.class);
        } catch (Exception e) {
            throw new IllegalStateException("Current published knowledge cannot be parsed", e);
        }

        var merged = knowledgeExtractor.prompt()
                .user("""
                        Capability: %s
                        Domain: %s
                        Current published knowledge version: %s
                        New target version: %s

                        CURRENT KNOWLEDGE:
                        %s

                        NEW KNOWLEDGE SOURCE:
                        %s

                        Merge the new knowledge into the current knowledge.
                        Preserve all valid existing rules unless the new source explicitly changes them.
                        Add new rules, examples, exceptions or expert guidance when justified.
                        Never invent unsupported business policy.
                        Return the complete resulting BusinessKnowledgeDocument for the new version.
                        """.formatted(capability, domain, current.getVersion(), version, current.getKnowledgeJson(), source))
                .call()
                .entity(BusinessKnowledgeDraft.class, spec -> spec.validateSchema());

        var knowledge = toDocument(capability, version, domain, merged);
        validateKnowledge(knowledge);
        return persistDraft(file, capability, domain, version, author, source, knowledge);
    }

    public KnowledgeVersionResponse intake(MultipartFile file,
                                           String capability,
                                           String domain,
                                           String version,
                                           String author) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A non-empty knowledge source file is required");
        }
        if (capability == null || capability.isBlank()) {
            throw new IllegalArgumentException("capability is required");
        }
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("version is required");
        }

        final String source;
        try {
            source = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read knowledge source", e);
        }

        var sourceType = inferSourceType(file.getOriginalFilename());
        if ("pdf".equals(sourceType)) {
            throw new IllegalArgumentException("PDF ingestion is not enabled in V0.5; convert the document to Markdown/text first");
        }
        BusinessKnowledgeDocument knowledge;
        if ("json".equals(sourceType)) {
            try {
                knowledge = objectMapper.readValue(source, BusinessKnowledgeDocument.class);
            } catch (Exception e) {
                throw new IllegalArgumentException("JSON knowledge source is not a valid BusinessKnowledgeDocument", e);
            }
            if (!capability.equals(knowledge.capability())) {
                throw new IllegalArgumentException("JSON capability does not match request capability");
            }
            if (!version.equals(knowledge.version())) {
                throw new IllegalArgumentException("JSON version does not match requested version");
            }
        } else {
            var draft = knowledgeExtractor.prompt()
                    .user("""
                            Target capability: %s
                            Domain: %s
                            Requested version: %s

                            SOURCE DOCUMENT:
                            %s

                            Build a structured business knowledge draft. Do not invent unsupported business rules.
                            """.formatted(capability, domain, version, source))
                    .call()
                    .entity(BusinessKnowledgeDraft.class, spec -> spec.validateSchema());
            knowledge = toDocument(capability, version, domain, draft);
        }

        validateKnowledge(knowledge);

        return persistDraft(file, capability, domain, version, author, source, knowledge);
    }

    public List<KnowledgeVersionResponse> list(String capability) {
        var entities = capability == null || capability.isBlank()
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByCapabilityOrderByCreatedAtDesc(capability);
        return entities.stream().map(entity -> KnowledgeVersionResponse.from(entity, model)).toList();
    }

    public KnowledgeVersionResponse get(long id) {
        return KnowledgeVersionResponse.from(require(id), model);
    }

    public BusinessKnowledgeDocument document(long id) {
        var entity = require(id);
        try {
            return objectMapper.readValue(entity.getKnowledgeJson(), BusinessKnowledgeDocument.class);
        } catch (IOException e) {
            throw new IllegalStateException("Knowledge JSON cannot be parsed: " + id, e);
        }
    }

    public BusinessKnowledgeVersionEntity require(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Knowledge version not found: " + id));
    }

    public BusinessKnowledgeVersionEntity review(long id, String reviewNotes) {
        var entity = require(id);
        if (entity.getStatus() != KnowledgeLifecycleStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT knowledge can be reviewed");
        }
        entity.markReviewed(reviewNotes);
        return repository.save(entity);
    }

    public BusinessKnowledgeVersionEntity publish(long id) {
        var entity = require(id);
        if (entity.getStatus() != KnowledgeLifecycleStatus.REVIEWED) {
            throw new IllegalStateException("Knowledge must be REVIEWED before publication");
        }

        repository.findFirstByCapabilityAndStatusOrderByPublishedAtDesc(
                        entity.getCapability(), KnowledgeLifecycleStatus.PUBLISHED)
                .filter(previous -> !previous.getId().equals(entity.getId()))
                .ifPresent(previous -> {
                    previous.supersede();
                    repository.save(previous);
                });

        entity.publish();
        var saved = repository.save(entity);
        publishHooks.forEach(hook -> hook.onPublished(saved));
        return saved;
    }

    private KnowledgeVersionResponse persistDraft(MultipartFile file,
                                                   String capability,
                                                   String domain,
                                                   String version,
                                                   String author,
                                                   String source,
                                                   BusinessKnowledgeDocument knowledge) {
        String normalizedJson;
        try {
            normalizedJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(knowledge);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialize normalized knowledge", e);
        }
        var sourceType = inferSourceType(file.getOriginalFilename());
        var entity = BusinessKnowledgeVersionEntity.draft(
                capability, domain, version,
                file.getOriginalFilename() == null ? "uploaded-source" : file.getOriginalFilename(),
                sourceType, sha256(source), source, normalizedJson, author);
        repository.save(entity);
        return KnowledgeVersionResponse.from(entity, model);
    }

    private BusinessKnowledgeDocument toDocument(String capability,
                                                 String version,
                                                 String domain,
                                                 BusinessKnowledgeDraft draft) {
        return new BusinessKnowledgeDocument(
                capability,
                version,
                domain,
                safe(draft.purpose()),
                safeList(draft.algorithm()),
                safeList(draft.matchingPriority()),
                safeList(draft.rules()),
                safeList(draft.exceptions()),
                safeList(draft.constraints()),
                draft.examples() == null ? List.of() : draft.examples().stream()
                        .map(example -> new com.aibusinessengine.ai.knowledge.BusinessKnowledgeExample(
                                safe(example.name()), safe(example.input()), safe(example.expectedDecision()), safe(example.rationale())))
                        .toList(),
                safeList(draft.expertGuidance()));
    }

    private void validateKnowledge(BusinessKnowledgeDocument knowledge) {
        if (knowledge.capability() == null || knowledge.capability().isBlank()) throw new IllegalArgumentException("Knowledge capability is missing");
        if (knowledge.version() == null || knowledge.version().isBlank()) throw new IllegalArgumentException("Knowledge version is missing");
        if (knowledge.algorithm() == null || knowledge.algorithm().isEmpty()) throw new IllegalArgumentException("Knowledge algorithm cannot be empty");
        if (knowledge.rules() == null || knowledge.rules().isEmpty()) throw new IllegalArgumentException("Knowledge rules cannot be empty");
        if (knowledge.constraints() == null || knowledge.constraints().isEmpty()) throw new IllegalArgumentException("Knowledge constraints cannot be empty");
    }

    private static String inferSourceType(String filename) {
        if (filename == null || !filename.contains(".")) return "text";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    private static String safe(String value) { return value == null ? "" : value; }
    private static <T> List<T> safeList(List<T> values) { return values == null ? List.of() : List.copyOf(values); }

    private static String sha256(String source) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute SHA-256", e);
        }
    }

    public record KnowledgeVersionResponse(
            long id,
            String capability,
            String domain,
            String version,
            String status,
            String sourceName,
            String sourceType,
            String checksumSha256,
            String author,
            Instant createdAt,
            Instant reviewedAt,
            Instant publishedAt,
            String model
    ) {
        static KnowledgeVersionResponse from(BusinessKnowledgeVersionEntity entity, String model) {
            return new KnowledgeVersionResponse(
                    entity.getId(), entity.getCapability(), entity.getDomain(), entity.getVersion(),
                    entity.getStatus().name(), entity.getSourceName(), entity.getSourceType(),
                    entity.getChecksumSha256(), entity.getAuthor(), entity.getCreatedAt(),
                    entity.getReviewedAt(), entity.getPublishedAt(), model);
        }
    }
}
