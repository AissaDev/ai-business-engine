package com.aibusinessengine.ai;

import com.aibusinessengine.ai.knowledge.BusinessKnowledgeContext;
import com.aibusinessengine.ai.knowledge.BusinessKnowledgeDocument;
import com.aibusinessengine.ai.knowledge.BusinessKnowledgeRetriever;
import com.aibusinessengine.audit.AiExecutionLog;
import com.aibusinessengine.audit.AiExecutionLogService;
import com.aibusinessengine.domain.AccountingEntry;
import com.aibusinessengine.domain.BankTransaction;
import com.aibusinessengine.domain.ReconciliationLine;
import com.aibusinessengine.domain.ReconciliationStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusinessAiEngine {
    private final ChatClient chatClient;
    private final BusinessKnowledgeService knowledgeService;
    private final BusinessKnowledgeRetriever knowledgeRetriever;
    private final ReconciliationResultValidator resultValidator;
    private final AiExecutionLogService executionLogService;
    private final ObjectMapper objectMapper;
    private final String model;

    public BusinessAiEngine(ChatClient.Builder chatClientBuilder,
                            BusinessKnowledgeService knowledgeService,
                            BusinessKnowledgeRetriever knowledgeRetriever,
                            ReconciliationResultValidator resultValidator,
                            AiExecutionLogService executionLogService,
                            ObjectMapper objectMapper,
                            @Value("${spring.ai.ollama.chat.options.model:qwen3:8b}") String model) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        You are the AI Business Execution Engine.
                        Execute the supplied business algorithm as written.
                        Do not invent business rules, accounting data, identifiers, or matches.
                        Retrieved business knowledge is authoritative for the capability.
                        If evidence is insufficient, prefer REVIEW or UNMATCHED according to the rules.
                        Return only the requested structured result.
                        """)
                .build();
        this.knowledgeService = knowledgeService;
        this.knowledgeRetriever = knowledgeRetriever;
        this.resultValidator = resultValidator;
        this.executionLogService = executionLogService;
        this.objectMapper = objectMapper;
        this.model = model;
    }

    public AiReconciliationResult executeReconciliation(List<BankTransaction> bankTransactions,
                                                        List<AccountingEntry> accountingEntries) {
        var knowledgeMetadata = knowledgeService.loadReconciliationKnowledge();
        var retrievalQuery = buildRetrievalQuery(bankTransactions, accountingEntries);
        BusinessKnowledgeContext knowledge = knowledgeRetriever.retrieve(
                knowledgeMetadata.capability(), retrievalQuery);

        if (knowledge.chunks().isEmpty()) {
            throw new IllegalStateException("No business knowledge was retrieved for capability "
                    + knowledgeMetadata.capability());
        }

        AiExecutionLog execution = executionLogService.start(
                knowledgeMetadata.capability(),
                knowledgeMetadata.version(),
                model,
                bankTransactions.size(),
                accountingEntries.size());

        try {
            var knowledgeContext = knowledge.asPromptContext();
            var userPrompt = """
                    Execute capability: %s
                    Knowledge version: %s

                    RETRIEVED BUSINESS KNOWLEDGE (RAG):
                    %s

                    INPUT BANK TRANSACTIONS (JSON; copy the numeric id field exactly):
                    %s

                    INPUT ACCOUNTING ENTRIES (JSON; copy the numeric id field exactly):
                    %s

                    Identifier and execution requirements:
                    - Execute the retrieved business algorithm in its stated order.
                    - Apply the matching priorities, rules and constraints exactly.
                    - The retrieved knowledge is the authoritative business policy for this capability.
                    - Do not invent missing data, identifiers, policies or hidden rules.
                    - Set bankTransactionId only to the numeric "id" of the corresponding bank transaction above.
                    - Set accountingEntryId only to the numeric "id" of a selected accounting entry above, or null when no entry is selected.
                    - Never use an array position, zero-based index, externalId, entryReference, or an invented identifier as an entity id.
                    - Copy every identifier exactly as supplied; never substitute 0 for a missing identifier.
                    - Produce exactly one line for every bank transaction, using each bank transaction id exactly once.
                    - An accounting entry id may be used at most once.
                    - A MATCHED line requires one accountingEntryId.
                    - REVIEW means the evidence is plausible but not safe enough for automatic matching.
                    - UNMATCHED means no acceptable candidate exists.
                    - Amount equality and date proximity are candidate filters, never proof of a match.
                    - MATCHED requires exactly one candidate plus a distinctive shared reference, identifier, or clearly compatible non-generic business label.
                    - Generic words such as CLIENT, INCONNU, VIREMENT or OPERATION are not distinctive evidence by themselves.
                    - A same-amount accounting entry with an unrelated or generic label must not be matched; choose UNMATCHED when no business evidence exists.
                    - If several candidates remain plausible without a discriminating reference, choose REVIEW.
                    - For REVIEW and UNMATCHED, accountingEntryId MUST be null.
                    - Confidence must be between 0 and 1 and reflect evidence strength.
                    - Explain each decision in one concise sentence.
                    """.formatted(
                    knowledgeMetadata.capability(),
                    knowledgeMetadata.version(),
                    knowledgeContext,
                    serializeKnowledge(bankTransactions),
                    serializeKnowledge(accountingEntries));

            var rawAiResult = chatClient.prompt()
                    .user(userPrompt)
                    .call()
                    .entity(AiReconciliationModelResult.class, spec -> spec.validateSchema());

            var aiResult = normalizeNonMatchedReferences(rawAiResult);
            resultValidator.validate(aiResult, bankTransactions, accountingEntries);

            var sources = knowledge.chunks().stream()
                    .map(chunk -> chunk.section() + ":" + chunk.title())
                    .distinct()
                    .toList();

            var enriched = new AiReconciliationResult(
                    execution.getId(),
                    knowledgeMetadata.capability(),
                    knowledgeMetadata.version(),
                    model,
                    aiResult.summary(),
                    aiResult.overallConfidence(),
                    aiResult.lines(),
                    aiResult.warnings(),
                    sources);

            executionLogService.completed(execution,
                    enriched.summary() + " | RAG chunks=" + knowledge.chunks().size());
            return enriched;
        } catch (Exception e) {
            executionLogService.failed(execution, e);
            throw e;
        }
    }

    private AiReconciliationModelResult normalizeNonMatchedReferences(AiReconciliationModelResult result) {
        if (result == null || result.lines() == null) {
            return result;
        }
        boolean removedCandidateIds = result.lines().stream()
                .anyMatch(line -> line != null
                        && line.status() != ReconciliationStatus.MATCHED
                        && line.accountingEntryId() != null);
        var normalizedLines = result.lines().stream()
                .map(line -> line != null
                        && line.status() != ReconciliationStatus.MATCHED
                        && line.accountingEntryId() != null
                        ? new ReconciliationLine(line.bankTransactionId(), null, line.status(), line.confidence(), line.reason())
                        : line)
                .toList();
        var warnings = new ArrayList<>(result.warnings() == null ? List.<String>of() : result.warnings());
        if (removedCandidateIds) {
            warnings.add("Accounting entry identifiers were removed from REVIEW/UNMATCHED decisions; these statuses do not establish a match.");
        }
        return new AiReconciliationModelResult(result.summary(), result.overallConfidence(), normalizedLines, warnings);
    }

    private String buildRetrievalQuery(List<BankTransaction> bankTransactions,
                                       List<AccountingEntry> accountingEntries) {
        var bankLabels = bankTransactions.stream()
                .map(BankTransaction::getLabel)
                .limit(8)
                .collect(Collectors.joining(" | "));
        var accountingLabels = accountingEntries.stream()
                .map(AccountingEntry::getLabel)
                .limit(8)
                .collect(Collectors.joining(" | "));
        return "Bank reconciliation. Need the validated algorithm, matching priority, rules, constraints, exceptions and relevant worked examples. "
                + "Bank labels: " + bankLabels + ". Accounting labels: " + accountingLabels + ".";
    }

    @SuppressWarnings("unused")
    private String serializeKnowledge(Object knowledge) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(knowledge);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize business knowledge", e);
        }
    }
}
