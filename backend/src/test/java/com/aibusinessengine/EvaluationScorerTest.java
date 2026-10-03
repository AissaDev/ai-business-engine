package com.aibusinessengine;

import com.aibusinessengine.domain.ReconciliationLine;
import com.aibusinessengine.domain.ReconciliationStatus;
import com.aibusinessengine.evaluation.domain.GoldenReconciliationDataset;
import com.aibusinessengine.evaluation.service.EvaluationScorer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EvaluationScorerTest {

    @Test
    void scoresExactMatchAndAmbiguitySeparately() {
        var dataset = new GoldenReconciliationDataset(
                "test",
                "build_bank_reconciliation",
                "test",
                List.of(
                        new GoldenReconciliationDataset.GoldenReconciliationCase(
                                "exact", "BNK-1", ReconciliationStatus.MATCHED, "ACC-1"),
                        new GoldenReconciliationDataset.GoldenReconciliationCase(
                                "review", "BNK-2", ReconciliationStatus.REVIEW, null)
                ));

        var actual = Map.of(
                "BNK-1", new ReconciliationLine(1L, 10L, ReconciliationStatus.MATCHED, 0.96, "exact"),
                "BNK-2", new ReconciliationLine(2L, null, ReconciliationStatus.REVIEW, 0.71, "ambiguous")
        );

        var result = new EvaluationScorer().score(dataset, actual);

        assertThat(result.score()).isEqualTo(1.0);
        assertThat(result.passedCases()).isEqualTo(2);
        assertThat(result.failedCases()).isZero();
        assertThat(result.statusAccuracy()).isEqualTo(1.0);
        assertThat(result.matchAccuracy()).isEqualTo(1.0);
    }

    @Test
    void missingDecisionIsAFailure() {
        var dataset = new GoldenReconciliationDataset(
                "test", "build_bank_reconciliation", "test",
                List.of(new GoldenReconciliationDataset.GoldenReconciliationCase(
                        "missing", "BNK-1", ReconciliationStatus.UNMATCHED, null)));

        var result = new EvaluationScorer().score(dataset, Map.of());

        assertThat(result.score()).isZero();
        assertThat(result.failedCases()).isEqualTo(1);
        assertThat(result.cases().getFirst().passed()).isFalse();
    }
}
