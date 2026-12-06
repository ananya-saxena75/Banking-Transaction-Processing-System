package com.ananya.bank_system.repository;

import com.ananya.bank_system.entity.FailedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FailedTransactionRepository
        extends JpaRepository<FailedTransaction, Long> {
}