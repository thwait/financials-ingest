package com.thwait.financials.ingest.repository;

import com.thwait.financials.ingest.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
