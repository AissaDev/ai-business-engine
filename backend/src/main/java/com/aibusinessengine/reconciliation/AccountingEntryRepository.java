package com.aibusinessengine.reconciliation;

import com.aibusinessengine.domain.AccountingEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountingEntryRepository extends JpaRepository<AccountingEntry, Long> {
    List<AccountingEntry> findAllByOrderByEntryDateDesc();
}
