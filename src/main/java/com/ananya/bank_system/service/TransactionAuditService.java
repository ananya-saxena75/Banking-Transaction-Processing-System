package com.ananya.bank_system.service;

import com.ananya.bank_system.entity.BankTransaction;
import com.ananya.bank_system.entity.TransactionAudit;
import com.ananya.bank_system.enums.TransactionStatus;
import com.ananya.bank_system.repository.TransactionAuditRepository;
import org.springframework.stereotype.Service;

@Service
public class TransactionAuditService {
    private final TransactionAuditRepository transactionAuditRepository;
    public TransactionAuditService(TransactionAuditRepository transactionAuditRepository) {
        this.transactionAuditRepository = transactionAuditRepository;
    }
    public void recordAudit(BankTransaction bankTransaction, String eventType,
                            TransactionStatus previousStatus, TransactionStatus newStatus, String reason) {

        TransactionAudit audit = new TransactionAudit();

        audit.setBankTransaction(bankTransaction);
        audit.setEventType(eventType);
        audit.setPreviousStatus(previousStatus);
        audit.setNewStatus(newStatus);
        audit.setReason(reason);
        audit.setProcessedByThread(Thread.currentThread().getName());

        transactionAuditRepository.save(audit);
    }

}
