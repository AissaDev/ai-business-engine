package com.aibusinessengine.evaluation.bank;

import com.aibusinessengine.ai.AiReconciliationResult;
import com.aibusinessengine.ai.BusinessAiEngine;
import com.aibusinessengine.domain.AccountingEntry;
import com.aibusinessengine.domain.BankTransaction;
import com.aibusinessengine.domain.ReconciliationLine;
import com.aibusinessengine.evaluation.domain.EvaluationCaseResult;
import com.aibusinessengine.evaluation.domain.EvaluationReport;
import com.aibusinessengine.evaluation.domain.GoldenReconciliationDataset;
import com.aibusinessengine.evaluation.runtime.BusinessCapabilityEvaluationAdapter;
import com.aibusinessengine.evaluation.runtime.EvaluationDatasetDescriptor;
import com.aibusinessengine.evaluation.service.EvaluationScorer;
import com.aibusinessengine.evaluation.service.GoldenDatasetLoader;
import com.aibusinessengine.reconciliation.AccountingEntryRepository;
import com.aibusinessengine.reconciliation.BankTransactionRepository;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class BankReconciliationEvaluationAdapter implements BusinessCapabilityEvaluationAdapter {
    private static final String CAPABILITY = "build_bank_reconciliation";
    private static final String DATASET = "bank-reconciliation-v1";

    private final GoldenDatasetLoader datasetLoader;
    private final BankTransactionRepository bankRepository;
    private final AccountingEntryRepository accountingRepository;
    private final BusinessAiEngine businessAiEngine;
    private final EvaluationScorer scorer = new EvaluationScorer();

    public BankReconciliationEvaluationAdapter(
            GoldenDatasetLoader datasetLoader,
            BankTransactionRepository bankRepository,
            AccountingEntryRepository accountingRepository,
            BusinessAiEngine businessAiEngine) {
        this.datasetLoader = datasetLoader;
        this.bankRepository = bankRepository;
        this.accountingRepository = accountingRepository;
        this.businessAiEngine = businessAiEngine;
    }

    @Override
    public String capability() {
        return CAPABILITY;
    }

    @Override
    public List<EvaluationDatasetDescriptor> datasets() {
        var dataset = datasetLoader.load(DATASET);
        return List.of(new EvaluationDatasetDescriptor(
                dataset.datasetKey(), dataset.capability(), dataset.description(), dataset.cases().size()));
    }

    @Override
    public boolean supports(String datasetKey) {
        return DATASET.equals(datasetKey);
    }

    @Override
    public EvaluationReport run(String datasetKey) {
        if (!supports(datasetKey)) {
            throw new IllegalArgumentException("Unsupported dataset for " + CAPABILITY + ": " + datasetKey);
        }

        GoldenReconciliationDataset dataset = datasetLoader.load(datasetKey);
        List<BankTransaction> banks = bankRepository.findAllByOrderByTransactionDateDesc();
        List<AccountingEntry> entries = accountingRepository.findAllByOrderByEntryDateDesc();
        AiReconciliationResult ai = businessAiEngine.executeReconciliation(banks, entries);

        Map<Long, AccountingEntry> accountingById = new HashMap<>();
        entries.forEach(entry -> accountingById.put(entry.getId(), entry));
        Map<String, ReconciliationLine> actualByExternalId = new HashMap<>();
        Map<Long, BankTransaction> banksById = new HashMap<>();
        banks.forEach(bank -> banksById.put(bank.getId(), bank));
        for (var line : ai.lines()) {
            var bank = banksById.get(line.bankTransactionId());
            if (bank != null) {
                actualByExternalId.put(bank.getExternalId(), new ReconciliationLine(
                        line.bankTransactionId(), line.accountingEntryId(), line.status(), line.confidence(), line.reason()));
            }
        }

        var scored = scorer.score(dataset, actualByExternalId);
        var correctedCases = scored.cases().stream().map(result -> strengthenReferenceValidation(
                result, actualByExternalId, accountingById)).toList();

        int passed = (int) correctedCases.stream().filter(EvaluationCaseResult::passed).count();
        int total = correctedCases.size();
        double score = total == 0 ? 0.0 : (double) passed / total;
        double statusAccuracy = total == 0 ? 0.0
                : correctedCases.stream().filter(EvaluationCaseResult::statusCorrect).count() / (double) total;
        double matchAccuracy = total == 0 ? 0.0
                : correctedCases.stream().filter(EvaluationCaseResult::matchCorrect).count() / (double) total;
        double meanConfidence = correctedCases.stream()
                .filter(EvaluationCaseResult::passed)
                .mapToDouble(EvaluationCaseResult::confidence)
                .average()
                .orElse(0.0);

        return new EvaluationReport(
                dataset.datasetKey(),
                dataset.capability(),
                ai.knowledgeVersion(),
                ai.model(),
                total,
                passed,
                total - passed,
                score,
                statusAccuracy,
                matchAccuracy,
                meanConfidence,
                correctedCases,
                ai.warnings());
    }

    private EvaluationCaseResult strengthenReferenceValidation(
            EvaluationCaseResult result,
            Map<String, ReconciliationLine> actualByExternalId,
            Map<Long, AccountingEntry> accountingById) {
        if (!result.passed() || result.actualAccountingReference() == null) {
            return result;
        }
        var line = actualByExternalId.get(result.bankExternalId());
        if (line == null || line.accountingEntryId() == null) {
            return result;
        }
        var accounting = accountingById.get(line.accountingEntryId());
        if (accounting == null) {
            return result;
        }
        boolean referenceCorrect = result.expectedAccountingReference() == null
                || result.expectedAccountingReference().equals(accounting.getEntryReference());
        boolean passed = result.statusCorrect() && result.matchCorrect() && referenceCorrect;
        String reason = passed
                ? result.reason()
                : "Statut correct mais référence comptable attendue non respectée";
        return new EvaluationCaseResult(
                result.caseId(),
                result.bankExternalId(),
                result.expectedStatus(),
                result.actualStatus(),
                result.expectedAccountingReference(),
                accounting.getEntryReference(),
                result.confidence(),
                result.statusCorrect(),
                referenceCorrect,
                passed,
                reason);
    }
}
