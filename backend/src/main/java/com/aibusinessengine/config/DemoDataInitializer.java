package com.aibusinessengine.config;

import com.aibusinessengine.domain.AccountingEntry;
import com.aibusinessengine.domain.BankTransaction;
import com.aibusinessengine.reconciliation.AccountingEntryRepository;
import com.aibusinessengine.reconciliation.BankTransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DemoDataInitializer {

    @Bean
    CommandLineRunner loadDemoData(BankTransactionRepository bankRepo,
                                   AccountingEntryRepository accountingRepo) {
        return args -> {
            if (bankRepo.count() > 0 || accountingRepo.count() > 0) {
                return;
            }

            var d1 = LocalDate.of(2026, 9, 29);
            var d2 = LocalDate.of(2026, 9, 30);
            var d3 = LocalDate.of(2026, 10, 1);

            bankRepo.save(new BankTransaction("BNK-1001", d1, "VIR SEPA CLIENT ACME / FACT 2026-09", new BigDecimal("12500.00"), "EUR", false));
            bankRepo.save(new BankTransaction("BNK-1002", d1, "FRAIS BANCAIRES SEPTEMBRE", new BigDecimal("48.50"), "EUR", false));
            bankRepo.save(new BankTransaction("BNK-1003", d2, "VIR SEPA CLIENT BETA / CONTRAT 7712", new BigDecimal("8300.00"), "EUR", false));
            bankRepo.save(new BankTransaction("BNK-1004", d3, "PRLV FOURNISSEUR OMEGA", new BigDecimal("-2140.75"), "EUR", false));
            bankRepo.save(new BankTransaction("BNK-1005", d3, "CHEQUE 004812", new BigDecimal("-980.00"), "EUR", false));
            bankRepo.save(new BankTransaction("BNK-1006", LocalDate.of(2026, 9, 28), "VIR CLIENT DELTA / DOSSIER 421", new BigDecimal("1500.00"), "EUR", false));
            bankRepo.save(new BankTransaction("BNK-1007", d2, "VIR ENTRANTE CLIENT INCONNU", new BigDecimal("2200.00"), "EUR", false));
            bankRepo.save(new BankTransaction("BNK-1008", d3, "DEBIT FRAIS INCONNU", new BigDecimal("-37.20"), "EUR", false));

            accountingRepo.save(new AccountingEntry("ACC-9001", d1, "411ACME", "Facture ACME 2026-09", new BigDecimal("12500.00"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9002", d1, "627100", "Frais bancaires septembre", new BigDecimal("48.50"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9003", d2, "411BETA", "Contrat BETA 7712", new BigDecimal("8300.00"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9004", d3, "401OMEGA", "Facture fournisseur OMEGA", new BigDecimal("-2140.75"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9005", d3, "512100", "Chèque 004812", new BigDecimal("-980.00"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9006", d2, "471000", "Operation sans rapprochement direct", new BigDecimal("-37.20"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9007", LocalDate.of(2026, 9, 30), "411DELTA", "Paiement client DELTA dossier 421", new BigDecimal("1500.00"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9008", d2, "411X", "Virement client X", new BigDecimal("2200.00"), "EUR", false));
            accountingRepo.save(new AccountingEntry("ACC-9009", d2, "411Y", "Virement client Y", new BigDecimal("2200.00"), "EUR", false));
        };
    }
}
