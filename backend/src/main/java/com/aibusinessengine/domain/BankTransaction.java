package com.aibusinessengine.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bank_transactions")
public class BankTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String externalId;
    private LocalDate transactionDate;
    private String label;
    private BigDecimal amount;
    private String currency;
    private boolean reconciled;
    @Version
    private long version;

    protected BankTransaction() {}

    public BankTransaction(String externalId, LocalDate transactionDate, String label,
                           BigDecimal amount, String currency, boolean reconciled) {
        this.externalId = externalId;
        this.transactionDate = transactionDate;
        this.label = label;
        this.amount = amount;
        this.currency = currency;
        this.reconciled = reconciled;
    }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public String getLabel() { return label; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public boolean isReconciled() { return reconciled; }
    public void markReconciled() { this.reconciled = true; }
    public void markUnreconciled() { this.reconciled = false; }
}
