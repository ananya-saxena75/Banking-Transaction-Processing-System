package com.ananya.bank_system.service;

import com.ananya.bank_system.dto.TransactionRequestDTO;
import com.ananya.bank_system.entity.BankTransaction;
import com.ananya.bank_system.entity.FailedTransaction;
import com.ananya.bank_system.enums.TransactionStatus;
import com.ananya.bank_system.repository.BankTransactionRepository;
import com.ananya.bank_system.repository.FailedTransactionRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class FailedTransactionService {

    private final BankTransactionRepository bankTransactionRepository;
    private final FailedTransactionRepository failedTransactionRepository;
    private final TransactionAuditService transactionAuditService;
    private final EntityManager entityManager;

    public FailedTransactionService(BankTransactionRepository bankTransactionRepository,
                                    FailedTransactionRepository failedTransactionRepository,
                                    TransactionAuditService transactionAuditService,EntityManager entityManager) {
        this.bankTransactionRepository = bankTransactionRepository;
        this.failedTransactionRepository = failedTransactionRepository;
        this.transactionAuditService = transactionAuditService;
        this.entityManager = entityManager;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(TransactionRequestDTO requestDTO,
            String failureReason, String errorCategory) {
            if (bankTransactionRepository.existsById(requestDTO.getTransactionId()))
                return;
        BankTransaction bankTransaction = new BankTransaction();

        bankTransaction.setTransactionId(requestDTO.getTransactionId());
        bankTransaction.setTransactionStatus(TransactionStatus.REJECTED);
        bankTransaction.setAmount(requestDTO.getAmount());
        bankTransaction.setSourceAccountNumber(requestDTO.getSourceAccount());
        bankTransaction.setDestinationAccountNumber(requestDTO.getDestinationAccount());
        bankTransaction.setTransactionType(requestDTO.getType());
        bankTransaction.setCreatedAt(LocalDateTime.now());
        bankTransaction.setProcessedAt(LocalDateTime.now());
        entityManager.persist(bankTransaction);
        entityManager.flush();

        FailedTransaction failedTransaction = new FailedTransaction();
        failedTransaction.setBankTransaction(bankTransaction);
        failedTransaction.setFailureReason(failureReason);
        failedTransaction.setErrorCategory(errorCategory);
        failedTransactionRepository.save(failedTransaction);
        transactionAuditService.recordAudit(
                bankTransaction, "RECEIVED", null,
                TransactionStatus.PENDING, null);

        transactionAuditService.recordAudit(bankTransaction, "REJECTED",
                TransactionStatus.PENDING, TransactionStatus.REJECTED,
                failureReason);

    }
}