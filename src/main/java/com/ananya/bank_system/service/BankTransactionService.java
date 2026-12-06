package com.ananya.bank_system.service;

import com.ananya.bank_system.dto.TransactionRequestDTO;
import com.ananya.bank_system.dto.TransactionResponseDTO;
import com.ananya.bank_system.entity.Account;
import com.ananya.bank_system.entity.BankTransaction;
import com.ananya.bank_system.enums.TransactionStatus;
import com.ananya.bank_system.exception.AccountNotFoundException;
import com.ananya.bank_system.exception.DuplicateTransactionException;
import com.ananya.bank_system.exception.InsufficientBalanceException;
import com.ananya.bank_system.exception.InvalidTransactionException;
import com.ananya.bank_system.repository.AccountRepository;
import com.ananya.bank_system.repository.BankTransactionRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;


import java.time.LocalDateTime;

@Service
public class BankTransactionService {
    private final BankTransactionRepository bankTransactionRepository;
    private final AccountRepository accountRepository;
    private final EntityManager entityManager;
    private final TransactionAuditService transactionAuditService;
    public BankTransactionService(BankTransactionRepository bankTransactionRepository, AccountRepository accountRepository,
                                  EntityManager entityManager, TransactionAuditService transactionAuditService) {
        this.bankTransactionRepository = bankTransactionRepository;
        this.accountRepository = accountRepository;
        this.entityManager = entityManager;
        this.transactionAuditService = transactionAuditService;
    }

    @Transactional
    public TransactionResponseDTO processTransaction(TransactionRequestDTO requestDTO){
        //check for duplicate id
        if(bankTransactionRepository.existsById(requestDTO.getTransactionId()))
            throw new DuplicateTransactionException("Transaction already exist: "+requestDTO.getTransactionId());

        //validate transaction request
        validateTransactionRequest(requestDTO);

        BankTransaction bankTransaction = new BankTransaction();
        bankTransaction.setCreatedAt(LocalDateTime.now());

        bankTransaction.setTransactionId(requestDTO.getTransactionId());
        bankTransaction.setAmount(requestDTO.getAmount());
        bankTransaction.setTransactionType(requestDTO.getType());
        bankTransaction.setSourceAccountNumber(requestDTO.getSourceAccount());
        bankTransaction.setDestinationAccountNumber(requestDTO.getDestinationAccount());
        bankTransaction.setTransactionStatus(TransactionStatus.PENDING);

        switch (requestDTO.getType()){
            case DEPOSIT -> deposit(bankTransaction, requestDTO);
            case TRANSFER ->  transfer(bankTransaction, requestDTO);
            case WITHDRAWAL ->   withdraw(bankTransaction, requestDTO);
        }
        bankTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        bankTransaction.setProcessedAt(LocalDateTime.now());
        entityManager.persist(bankTransaction);
        entityManager.flush();

        transactionAuditService.recordAudit(bankTransaction,"RECEIVED",
                null,TransactionStatus.PENDING,null);
        transactionAuditService.recordAudit(bankTransaction,"COMPLETED",
                TransactionStatus.PENDING,TransactionStatus.SUCCESS,null);
        return mapToResponseDTO(bankTransaction);
    }

    private void validateTransactionRequest(
            TransactionRequestDTO requestDTO) {

        String source = requestDTO.getSourceAccount();
        String destination = requestDTO.getDestinationAccount();

        switch (requestDTO.getType()) {

            case DEPOSIT:

                if (destination == null || destination.isBlank()) {
                    throw new InvalidTransactionException(
                            "Destination account is required");
                }

                if (source != null) {
                    throw new InvalidTransactionException(
                            "Deposit must not contain a source account");
                }

                break;

            case WITHDRAWAL:

                if (source == null || source.isBlank()) {
                    throw new InvalidTransactionException(
                            "Source account is required");
                }

                if (destination != null) {
                    throw new InvalidTransactionException(
                            "Withdrawal must not contain a destination account");
                }

                break;

            case TRANSFER:

                if (source == null || source.isBlank() ||
                        destination == null || destination.isBlank()) {

                    throw new InvalidTransactionException(
                            "Both accounts are required for transfer");
                }

                if (source.equals(destination)) {
                    throw new InvalidTransactionException(
                            "Source and destination cannot be the same");
                }

                break;
        }
    }

    private void deposit(BankTransaction bankTransaction,TransactionRequestDTO requestDTO) {
        Account destination=accountRepository.findByAccountNumberForUpdate(requestDTO.getDestinationAccount())
                .orElseThrow(()->new AccountNotFoundException("Account not found "+requestDTO.getDestinationAccount()));

        if (!"ACTIVE".equals(destination.getAccountStatus())) {
              throw new InvalidTransactionException("Account is not active "+requestDTO.getDestinationAccount());
            }

        destination.setBalance(destination.getBalance().add(requestDTO.getAmount()));
        bankTransaction.setDestinationAccount(destination);

    }

    private void withdraw(BankTransaction bankTransaction,TransactionRequestDTO requestDTO) {
        Account source=accountRepository.findByAccountNumberForUpdate(requestDTO.getSourceAccount())
                .orElseThrow(()->new AccountNotFoundException("Account not found "+requestDTO.getSourceAccount()));

        if (!"ACTIVE".equals(source.getAccountStatus())) {
            throw new InvalidTransactionException("Account is not active "+requestDTO.getSourceAccount());
        }

        if(source.getBalance().compareTo(requestDTO.getAmount()) <0){
            throw new InsufficientBalanceException("Insufficient balance "+source.getAccountNumber());
        }

        source.setBalance(source.getBalance().subtract(requestDTO.getAmount()));
        bankTransaction.setSourceAccount(source);
    }

    private void transfer(BankTransaction bankTransaction,TransactionRequestDTO requestDTO) {

        String sourceNumber = requestDTO.getSourceAccount();
        String destinationNumber = requestDTO.getDestinationAccount();

        Account source;
        Account destination;

        if (sourceNumber.compareTo(destinationNumber) < 0) {

            source = accountRepository
                    .findByAccountNumberForUpdate(sourceNumber)
                    .orElseThrow(() -> new AccountNotFoundException(
                            "Account not found: " + sourceNumber));

            destination = accountRepository
                    .findByAccountNumberForUpdate(destinationNumber)
                    .orElseThrow(() -> new AccountNotFoundException(
                            "Account not found: " + destinationNumber));

        } else {

            destination = accountRepository
                    .findByAccountNumberForUpdate(destinationNumber)
                    .orElseThrow(() -> new AccountNotFoundException(
                            "Account not found: " + destinationNumber));

            source = accountRepository
                    .findByAccountNumberForUpdate(sourceNumber)
                    .orElseThrow(() -> new AccountNotFoundException(
                            "Account not found: " + sourceNumber));
        }

        if (!"ACTIVE".equals(source.getAccountStatus())) {
            throw new InvalidTransactionException("Source Account is not active "+requestDTO.getSourceAccount());
        }
        if (!"ACTIVE".equals(destination.getAccountStatus())) {
            throw new InvalidTransactionException("Destination Account is not active "+requestDTO.getDestinationAccount());
        }

        if(source.getBalance().compareTo(requestDTO.getAmount()) <0){
            throw new InsufficientBalanceException("Insufficient balance "+source.getAccountNumber());
        }
        source.setBalance(source.getBalance().subtract(requestDTO.getAmount()));
        destination.setBalance(destination.getBalance().add(requestDTO.getAmount()));
        bankTransaction.setSourceAccount(source);
        bankTransaction.setDestinationAccount(destination);
    }

    private TransactionResponseDTO mapToResponseDTO(BankTransaction bankTransaction) {

        TransactionResponseDTO response = new TransactionResponseDTO();

        response.setTransactionId(bankTransaction.getTransactionId());
        response.setSourceAccount(bankTransaction.getSourceAccountNumber());
        response.setDestinationAccount(bankTransaction.getDestinationAccountNumber());
        response.setAmount(bankTransaction.getAmount());
        response.setType(bankTransaction.getTransactionType());
        response.setStatus(bankTransaction.getTransactionStatus());
        response.setCreatedAt(bankTransaction.getCreatedAt());
        response.setProcessedAt(bankTransaction.getProcessedAt());

        return response;
    }
}
