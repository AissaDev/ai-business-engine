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
@Table(name = "accounting_entries")
public class AccountingEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String entryReference;
    private LocalDate entryDate;
    private String account;
    private String label;
    private BigDecimal amount;
    private String currency;
    private boolean reconciled;
    @Version
    private long version;

    protected AccountingEntry() {}

    public AccountingEntry(String entryReference, LocalDate entryDate, String account,
                           String label, BigDecimal amount, String currency, boolean reconciled) {
        this.entryReference = entryReference;
        this.entryDate = entryDate;
        this.account = account;
        this.label = label;
        this.amount = amount;
        this.currency = currency;
        this.reconciled = reconciled;
    }

    public Long getId() { return id; }
    public String getEntryReference() { return entryReference; }
    public LocalDate getEntryDate() { return entryDate; }
    public String getAccount() { return account; }
    public String getLabel() { return label; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public boolean isReconciled() { return reconciled; }
    public void markReconciled() { this.reconciled = true; }
    public void markUnreconciled() { this.reconciled = false; }
}
