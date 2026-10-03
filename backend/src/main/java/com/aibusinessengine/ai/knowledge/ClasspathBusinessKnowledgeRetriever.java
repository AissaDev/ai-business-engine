package com.aibusinessengine.ai.knowledge;

import com.aibusinessengine.ai.BusinessKnowledgeService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Local fallback used without the rag profile. It preserves the same retrieval contract
 * while returning the structured business knowledge directly.
 */
@Service
@Profile("!rag")
public class ClasspathBusinessKnowledgeRetriever implements BusinessKnowledgeRetriever {

    private final BusinessKnowledgeService knowledgeService;

    public ClasspathBusinessKnowledgeRetriever(BusinessKnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @Override
    public BusinessKnowledgeContext retrieve(String capability, String query) {
        var knowledge = knowledgeService.loadReconciliationKnowledge();
        if (!knowledge.capability().equals(capability)) {
            throw new IllegalArgumentException("Unknown business capability: " + capability);
        }

        List<KnowledgeChunk> chunks = new ArrayList<>();
        chunks.add(new KnowledgeChunk(
                capability + ":purpose",
                capability,
                knowledge.version(),
                "purpose",
                "Purpose",
                knowledge.purpose(),
                "classpath:knowledge/bank-reconciliation.json"));
        chunks.add(new KnowledgeChunk(
                capability + ":algorithm",
                capability,
                knowledge.version(),
                "algorithm",
                "Business algorithm",
                String.join("\n", numbered(knowledge.algorithm())),
                "classpath:knowledge/bank-reconciliation.json"));
        chunks.add(new KnowledgeChunk(
                capability + ":priority",
                capability,
                knowledge.version(),
                "matchingPriority",
                "Matching priorities",
                String.join("\n", numbered(knowledge.matchingPriority())),
                "classpath:knowledge/bank-reconciliation.json"));
        chunks.add(new KnowledgeChunk(
                capability + ":rules",
                capability,
                knowledge.version(),
                "rules",
                "Business rules",
                String.join("\n", numbered(knowledge.rules())),
                "classpath:knowledge/bank-reconciliation.json"));
        chunks.add(new KnowledgeChunk(
                capability + ":exceptions",
                capability,
                knowledge.version(),
                "exceptions",
                "Business exceptions",
                String.join("\n", numbered(knowledge.exceptions() == null ? List.of() : knowledge.exceptions())),
                "classpath:knowledge/bank-reconciliation.json"));
        chunks.add(new KnowledgeChunk(
                capability + ":constraints",
                capability,
                knowledge.version(),
                "constraints",
                "Execution constraints",
                String.join("\n", numbered(knowledge.constraints())),
                "classpath:knowledge/bank-reconciliation.json"));
        chunks.add(new KnowledgeChunk(
                capability + ":examples",
                capability,
                knowledge.version(),
                "examples",
                "Worked examples",
                knowledge.examples().stream()
                        .map(example -> "- %s\n  Input: %s\n  Expected: %s\n  Rationale: %s"
                                .formatted(example.name(), example.input(), example.expectedDecision(), example.rationale()))
                        .reduce((a, b) -> a + "\n" + b)
                        .orElse("No examples."),
                "classpath:knowledge/bank-reconciliation.json"));
        chunks.add(new KnowledgeChunk(
                capability + ":expert-guidance",
                capability,
                knowledge.version(),
                "expertGuidance",
                "Expert guidance",
                String.join("\n", numbered(knowledge.expertGuidance())),
                "classpath:knowledge/bank-reconciliation.json"));

        return new BusinessKnowledgeContext(capability, knowledge.version(), chunks);
    }

    private static List<String> numbered(List<String> values) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            result.add((i + 1) + ". " + values.get(i));
        }
        return result;
    }
}
