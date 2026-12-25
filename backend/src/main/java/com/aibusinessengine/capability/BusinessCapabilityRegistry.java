package com.aibusinessengine.capability;

import com.aibusinessengine.ai.BusinessKnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class BusinessCapabilityRegistry {
    private final Map<String, BusinessCapabilityDefinition> definitions;
    private final Map<String, BusinessCapabilityHandler> handlers;

    @Autowired
    public BusinessCapabilityRegistry(List<BusinessCapabilityHandler> handlers, BusinessKnowledgeService knowledgeService) {
        this(handlers, knowledgeService.loadReconciliationKnowledge().version());
    }

    public BusinessCapabilityRegistry(List<BusinessCapabilityHandler> handlers) {
        this(handlers, "1.0.0");
    }

    private BusinessCapabilityRegistry(List<BusinessCapabilityHandler> handlers, String bankKnowledgeVersion) {
        this.definitions = new LinkedHashMap<>();
        this.handlers = new LinkedHashMap<>();

        register(
                new BusinessCapabilityDefinition(
                        "build_bank_reconciliation",
                        "finance",
                        "Rapprocher les mouvements bancaires avec les écritures comptables selon l'algorithme métier versionné.",
                        bankKnowledgeVersion,
                        "AI_BUSINESS_EXECUTION",
                        "from (ISO date, optional), to (ISO date, optional)",
                        "Lancer le rapprochement bancaire de septembre | Effectue un rapprochement complet"
                ),
                handlers);

        register(
                new BusinessCapabilityDefinition(
                        "search_business_knowledge",
                        "knowledge",
                        "Rechercher dans la connaissance métier versionnée et expliquer les règles ou algorithmes pertinents.",
                        "1.0.0",
                        "KNOWLEDGE_RETRIEVAL",
                        "query (natural-language query)",
                        "Explique les règles du rapprochement bancaire | Quelle est la priorité entre référence et montant ?"
                ),
                handlers);

        definitions.keySet().stream()
                .filter(capability -> !this.handlers.containsKey(capability))
                .findFirst()
                .ifPresent(capability -> {
                    throw new IllegalStateException("No handler registered for capability: " + capability);
                });
    }

    public List<BusinessCapabilityDefinition> list() {
        return List.copyOf(definitions.values());
    }

    public BusinessCapabilityDefinition definition(String capability) {
        var definition = definitions.get(capability);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown business capability: " + capability);
        }
        return definition;
    }

    public CapabilityExecutionResult execute(String capability, Map<String, String> parameters) {
        definition(capability);
        var handler = handlers.get(capability);
        if (handler == null) {
            throw new IllegalStateException("No handler registered for capability: " + capability);
        }
        return handler.execute(parameters);
    }

    public String promptCatalog() {
        return list().stream()
                .map(definition -> "- %s | domain=%s | mode=%s | knowledge=%s | parameters=%s | examples=%s | %s"
                        .formatted(
                                definition.name(),
                                definition.domain(),
                                definition.executionMode(),
                                definition.knowledgeVersion(),
                                definition.parameters(),
                                definition.examples(),
                                definition.description()))
                .reduce((left, right) -> left + "\n" + right)
                .orElse("No business capability is currently registered.");
    }

    private void register(BusinessCapabilityDefinition definition,
                          List<BusinessCapabilityHandler> availableHandlers) {
        definitions.put(definition.name(), definition);
        availableHandlers.stream()
                .filter(handler -> handler.capabilityName().equals(definition.name()))
                .findFirst()
                .ifPresent(handler -> handlers.put(definition.name(), handler));
    }
}
