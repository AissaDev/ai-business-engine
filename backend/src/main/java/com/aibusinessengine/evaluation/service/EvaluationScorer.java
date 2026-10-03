package com.aibusinessengine.evaluation.service;

import com.aibusinessengine.domain.ReconciliationLine;
import com.aibusinessengine.domain.ReconciliationStatus;
import com.aibusinessengine.evaluation.domain.EvaluationCaseResult;
import com.aibusinessengine.evaluation.domain.GoldenReconciliationDataset;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EvaluationScorer {

    public ScoredReport score(GoldenReconciliationDataset dataset, Map<String, ReconciliationLine> actualByExternalId) {
        List<EvaluationCaseResult> results = new ArrayList<>();
        int statusCorrectCount = 0;
        int matchCorrectCount = 0;
        int passed = 0;
        double confidenceSum = 0.0;
        int confidenceCount = 0;

        for (var expected : dataset.cases()) {
            var actual = actualByExternalId.get(expected.bankExternalId());
            if (actual == null) {
                results.add(new EvaluationCaseResult(
                        expected.caseId(), expected.bankExternalId(), expected.expectedStatus(), null,
                        expected.expectedAccountingReference(), null, 0.0, false, false, false,
                        "Aucune décision AI pour ce mouvement bancaire"));
                continue;
            }

            boolean statusCorrect = actual.status() == expected.expectedStatus();
            String actualAccountingReference = null;
            if (actual.accountingEntryId() != null) {
                actualAccountingReference = String.valueOf(actual.accountingEntryId());
            }
            boolean matchCorrect = expected.expectedStatus() != ReconciliationStatus.MATCHED
                    ? actual.accountingEntryId() == null
                    : actual.accountingEntryId() != null;
            boolean passedCase = statusCorrect && matchCorrect;
            if (statusCorrect) statusCorrectCount++;
            if (matchCorrect) matchCorrectCount++;
            if (passedCase) {
                passed++;
                confidenceSum += actual.confidence();
                confidenceCount++;
            }

            results.add(new EvaluationCaseResult(
                    expected.caseId(), expected.bankExternalId(), expected.expectedStatus(), actual.status(),
                    expected.expectedAccountingReference(), actualAccountingReference, actual.confidence(),
                    statusCorrect, matchCorrect, passedCase, actual.reason()));
        }

        int total = dataset.cases().size();
        double statusAccuracy = ratio(statusCorrectCount, total);
        double matchAccuracy = ratio(matchCorrectCount, total);
        double score = results.stream().mapToDouble(x -> x.passed() ? 1.0 : 0.0).average().orElse(0.0);
        double meanConfidence = confidenceCount == 0 ? 0.0 : confidenceSum / confidenceCount;
        return new ScoredReport(results, passed, total - passed, score, statusAccuracy, matchAccuracy, meanConfidence);
    }

    private static double ratio(int numerator, int denominator) {
        return denominator == 0 ? 0.0 : (double) numerator / denominator;
    }

    public record ScoredReport(
            List<EvaluationCaseResult> cases,
            int passedCases,
            int failedCases,
            double score,
            double statusAccuracy,
            double matchAccuracy,
            double meanConfidenceOnCorrect
    ) {}
}
