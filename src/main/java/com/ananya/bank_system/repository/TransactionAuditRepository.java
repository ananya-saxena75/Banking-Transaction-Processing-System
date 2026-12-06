package com.ananya.bank_system.repository;

import com.ananya.bank_system.entity.TransactionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionAuditRepository
        extends JpaRepository<TransactionAudit, Long> {
}