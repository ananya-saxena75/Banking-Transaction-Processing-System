package com.ananya.bank_system.service;

import com.ananya.bank_system.dto.TransactionRequestDTO;
import com.ananya.bank_system.dto.TransactionResponseDTO;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Service
public class TransactionExecutorService {

    private final ExecutorService transactionExecutor;
    private final TransactionProcessorService transactionProcessorService;

    public TransactionExecutorService(
            ExecutorService transactionExecutor,
            TransactionProcessorService transactionProcessorService) {

        this.transactionExecutor = transactionExecutor;
        this.transactionProcessorService = transactionProcessorService;
    }
    public CompletableFuture<TransactionResponseDTO> submitTransaction(
            TransactionRequestDTO requestDTO) {

        return CompletableFuture.supplyAsync(
                () -> transactionProcessorService.process(requestDTO),
                transactionExecutor
        );
    }
}