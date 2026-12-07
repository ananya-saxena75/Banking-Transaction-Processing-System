package com.ananya.bank_system.controller;

import com.ananya.bank_system.dto.TransactionRequestDTO;
import com.ananya.bank_system.dto.TransactionResponseDTO;
import com.ananya.bank_system.service.TransactionExecutorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transactions")
public class BankTransactionController {

    private final TransactionExecutorService transactionExecutorService;

    public BankTransactionController(TransactionExecutorService transactionExecutorService) {
        this.transactionExecutorService = transactionExecutorService;
    }

    @PostMapping
    public CompletableFuture<TransactionResponseDTO> create(
            @Valid @RequestBody TransactionRequestDTO request) {

        return transactionExecutorService.submitTransaction(request);
    }
}