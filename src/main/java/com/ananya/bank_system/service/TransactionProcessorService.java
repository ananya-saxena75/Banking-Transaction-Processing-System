package com.ananya.bank_system.service;

import com.ananya.bank_system.dto.TransactionRequestDTO;
import com.ananya.bank_system.dto.TransactionResponseDTO;
import com.ananya.bank_system.exception.AccountNotFoundException;
import com.ananya.bank_system.exception.DuplicateTransactionException;
import com.ananya.bank_system.exception.InsufficientBalanceException;
import com.ananya.bank_system.exception.InvalidTransactionException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class TransactionProcessorService {

    private final BankTransactionService bankTransactionService;
    private final FailedTransactionService failedTransactionService;
    private static final Logger logger =
            LoggerFactory.getLogger(TransactionProcessorService.class);

    public TransactionProcessorService(BankTransactionService bankTransactionService,
            FailedTransactionService failedTransactionService) {

        this.bankTransactionService = bankTransactionService;
        this.failedTransactionService = failedTransactionService;
    }
    public TransactionResponseDTO process(
            TransactionRequestDTO requestDTO) {
        logger.info(
                "Transaction received: transactionId={}, type={}, thread={}",
                requestDTO.getTransactionId(),
                requestDTO.getType(),
                Thread.currentThread().getName()
        );

        try {
            TransactionResponseDTO response =
                    bankTransactionService.processTransaction(requestDTO);

            logger.info(
                    "Transaction completed: transactionId={}, status={}",
                    response.getTransactionId(),
                    response.getStatus()
            );

            return response;
        }
        catch (InsufficientBalanceException ex) {

            logger.warn(
                    "Transaction rejected: transactionId={}, reason={}",
                    requestDTO.getTransactionId(),
                    ex.getMessage()
            );

            failedTransactionService.recordFailure(
                    requestDTO,
                    ex.getMessage(),
                    "INSUFFICIENT_BALANCE"
            );

            throw ex;
        }
        catch(AccountNotFoundException ex) {
            logger.warn(
                    "Transaction rejected: transactionId={}, reason={}",
                    requestDTO.getTransactionId(),
                    ex.getMessage()
            );

            failedTransactionService.recordFailure(
                    requestDTO,
                    ex.getMessage(),
                    "ACCOUNT_NOT_FOUND"
            );
            throw ex;
        }
        catch (InvalidTransactionException ex){
            logger.warn(
                    "Transaction rejected: transactionId={}, reason={}",
                    requestDTO.getTransactionId(),
                    ex.getMessage()
            );
            failedTransactionService.recordFailure(
                    requestDTO,
                    ex.getMessage(),
                    "INVALID_TRANSACTION"
            );
            throw ex;
        }
        catch (DuplicateTransactionException ex) {
            logger.warn(
                    "Duplicate transaction: transactionId={}, reason={}",
                    requestDTO.getTransactionId(),
                    ex.getMessage()
            );

            throw ex;
        }
        catch (RuntimeException ex) {
            logger.error(
                    "Technical failure: transactionId={}, reason={}",
                    requestDTO.getTransactionId(),
                    ex.getMessage(),
                    ex
            );

            throw ex;
        }
    }
}