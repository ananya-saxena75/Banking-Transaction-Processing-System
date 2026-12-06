package com.ananya.bank_system.controller;

import com.ananya.bank_system.dto.TransactionRequestDTO;
import com.ananya.bank_system.dto.TransactionResponseDTO;
import com.ananya.bank_system.entity.BankTransaction;
import com.ananya.bank_system.service.BankTransactionService;
import com.ananya.bank_system.service.TransactionProcessorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class BankTransactionController {

    private final TransactionProcessorService transactionProcessorService;

    public BankTransactionController(TransactionProcessorService transactionProcessorService) {
        this.transactionProcessorService = transactionProcessorService;
    }

    @PostMapping
    public TransactionResponseDTO create(@Valid @RequestBody TransactionRequestDTO request) {
        return transactionProcessorService.process(request);

    }
}