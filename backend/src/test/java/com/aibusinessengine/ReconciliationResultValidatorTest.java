package com.aibusinessengine;

import com.aibusinessengine.ai.AiReconciliationModelResult;
import com.aibusinessengine.ai.ReconciliationResultValidator;
import com.aibusinessengine.domain.BankTransaction;
import com.aibusinessengine.domain.ReconciliationLine;
import com.aibusinessengine.domain.ReconciliationStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReconciliationResultValidatorTest {
    private final ReconciliationResultValidator validator = new ReconciliationResultValidator();

    @Test
    void acceptsOneLinePerBankTransaction() {
        var bank = new BankTransaction("BNK-1", LocalDate.of(2026, 10, 1), "TEST", new BigDecimal("10.00"), "EUR", false);
        setId(bank, 1L);
        var result = new AiReconciliationModelResult(
                "ok", 0.9,
                List.of(new ReconciliationLine(1L, null, ReconciliationStatus.UNMATCHED, 0.9, "No candidate")),
                List.of());

        assertDoesNotThrow(() -> validator.validate(result, List.of(bank), List.of()));
    }

    @Test
    void rejectsMissingBankDecision() {
        var bank = new BankTransaction("BNK-1", LocalDate.of(2026, 10, 1), "TEST", new BigDecimal("10.00"), "EUR", false);
        setId(bank, 1L);
        var result = new AiReconciliationModelResult(
                "ok", 0.9,
                List.of(), List.of());

        assertThrows(IllegalStateException.class, () -> validator.validate(result, List.of(bank), List.of()));
    }

    @Test
    void rejectsAccountingEntryIdForReviewDecision() {
        var bank = new BankTransaction("BNK-1", LocalDate.of(2026, 10, 1), "TEST", new BigDecimal("10.00"), "EUR", false);
        setId(bank, 1L);
        var accounting = new com.aibusinessengine.domain.AccountingEntry(
                "ACC-1", LocalDate.of(2026, 10, 1), "411", "TEST", new BigDecimal("10.00"), "EUR", false);
        setAccountingId(accounting, 2L);
        var result = new AiReconciliationModelResult(
                "review", 0.5,
                List.of(new ReconciliationLine(1L, 2L, ReconciliationStatus.REVIEW, 0.5, "Ambiguous")),
                List.of());

        assertThrows(IllegalStateException.class, () -> validator.validate(result, List.of(bank), List.of(accounting)));
    }

    private static void setAccountingId(com.aibusinessengine.domain.AccountingEntry entity, long id) {
        try {
            var field = com.aibusinessengine.domain.AccountingEntry.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static void setId(BankTransaction entity, long id) {
        try {
            var field = BankTransaction.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
