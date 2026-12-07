package com.ananya.bank_system;

import com.ananya.bank_system.dto.TransactionRequestDTO;
import com.ananya.bank_system.entity.Account;
import com.ananya.bank_system.enums.TransactionType;
import com.ananya.bank_system.repository.AccountRepository;
import com.ananya.bank_system.service.TransactionExecutorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import com.ananya.bank_system.dto.TransactionResponseDTO;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import com.ananya.bank_system.enums.TransactionStatus;
import com.ananya.bank_system.exception.InsufficientBalanceException;
import static org.junit.jupiter.api.Assertions.*;
import com.ananya.bank_system.exception.DuplicateTransactionException;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class ConcurrentTransactionTest {
    @Autowired
    private TransactionExecutorService transactionExecutorService;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void testConcurrentWithdrawals() throws InterruptedException {
        Account account = accountRepository
                .findByAccountNumber("ACC1001")
                .orElseThrow();
        account.setBalance(new BigDecimal("10000.00"));

        accountRepository.saveAndFlush(account);

        TransactionRequestDTO request1 = new TransactionRequestDTO();
        request1.setSourceAccount("ACC1001");
        request1.setAmount(new BigDecimal("7000.00"));
        request1.setType(TransactionType.WITHDRAWAL);

        TransactionRequestDTO request2 = new TransactionRequestDTO();
        request2.setSourceAccount("ACC1001");
        request2.setAmount(new BigDecimal("5000.00"));
        request2.setType(TransactionType.WITHDRAWAL);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        request1.setTransactionId("TEST-" + UUID.randomUUID());
        request2.setTransactionId("TEST-" + UUID.randomUUID());

        CompletableFuture<TransactionResponseDTO> future1 =
                CompletableFuture.supplyAsync(
                        () -> submitWithdrawal(request1, ready, start)
                );

        CompletableFuture<TransactionResponseDTO> future2 =
                CompletableFuture.supplyAsync(
                        () -> submitWithdrawal(request2, ready, start)
                );
        assertTrue(ready.await(5, TimeUnit.SECONDS));

        start.countDown();
        boolean success1 = isSuccessful(future1);
        boolean success2 = isSuccessful(future2);

        assertNotEquals(success1, success2);
        Account updatedAccount = accountRepository
                .findByAccountNumber("ACC1001")
                .orElseThrow();

        BigDecimal expectedBalance = success1
                ? new BigDecimal("3000.00")
                : new BigDecimal("5000.00");

        assertEquals(
                0,
                expectedBalance.compareTo(updatedAccount.getBalance()),
                "Incorrect final account balance"
        );
        System.out.println("Withdrawal 1 successful: " + success1);
        System.out.println("Withdrawal 2 successful: " + success2);
        System.out.println("Final balance: " + updatedAccount.getBalance());
    }
    private TransactionResponseDTO submitWithdrawal(
            TransactionRequestDTO request,
            CountDownLatch ready,
            CountDownLatch start) {

        ready.countDown();

        try {
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Start timeout");
            }

            return transactionExecutorService
                    .submitTransaction(request)
                    .join();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private boolean isSuccessful(
            CompletableFuture<TransactionResponseDTO> future) {

        try {
            TransactionResponseDTO response =
                    future.get(30, TimeUnit.SECONDS);

            assertEquals(TransactionStatus.SUCCESS,
                    response.getStatus());

            return true;

        } catch (ExecutionException e) {

            assertInstanceOf(
                    InsufficientBalanceException.class,
                    e.getCause()
            );

            return false;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);

        } catch (TimeoutException e) {
            throw new AssertionError("Transaction timed out", e);
        }
    }

    @Test
    void testConcurrentDuplicateTransactions()
            throws InterruptedException {

        Account account = accountRepository
                .findByAccountNumber("ACC1001")
                .orElseThrow();

        account.setBalance(new BigDecimal("10000.00"));
        accountRepository.saveAndFlush(account);

        String transactionId = "TEST-" + UUID.randomUUID();

        TransactionRequestDTO request1 = new TransactionRequestDTO();
        request1.setTransactionId(transactionId);
        request1.setDestinationAccount("ACC1001");
        request1.setAmount(new BigDecimal("2000.00"));
        request1.setType(TransactionType.DEPOSIT);

        TransactionRequestDTO request2 = new TransactionRequestDTO();
        request2.setTransactionId(transactionId);
        request2.setDestinationAccount("ACC1001");
        request2.setAmount(new BigDecimal("2000.00"));
        request2.setType(TransactionType.DEPOSIT);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        CompletableFuture<TransactionResponseDTO> future1 =
                CompletableFuture.supplyAsync(
                        () -> submitWithdrawal(request1, ready, start)
                );

        CompletableFuture<TransactionResponseDTO> future2 =
                CompletableFuture.supplyAsync(
                        () -> submitWithdrawal(request2, ready, start)
                );

        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();

        boolean success1 = isDepositSuccessful(future1);
        boolean success2 = isDepositSuccessful(future2);

        assertNotEquals(success1, success2);

        Account updatedAccount = accountRepository
                .findByAccountNumber("ACC1001")
                .orElseThrow();

        assertEquals(
                0,
                new BigDecimal("12000.00")
                        .compareTo(updatedAccount.getBalance())
        );

        System.out.println("Deposit 1 successful: " + success1);
        System.out.println("Deposit 2 successful: " + success2);
        System.out.println("Final balance: " + updatedAccount.getBalance());
    }

    private boolean isDepositSuccessful(
            CompletableFuture<TransactionResponseDTO> future) {

        try {
            TransactionResponseDTO response =
                    future.get(30, TimeUnit.SECONDS);

            assertEquals(TransactionStatus.SUCCESS,
                    response.getStatus());

            return true;

        } catch (ExecutionException e) {

            Throwable cause = e.getCause();

            while (cause != null) {
                if (cause instanceof DuplicateTransactionException) {
                    return false;
                }

                if (cause instanceof java.sql.SQLException sqlException
                        && sqlException.getErrorCode() == 1062) {
                    return false;
                }

                cause = cause.getCause();
            }

            throw new AssertionError("Unexpected transaction failure", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);

        } catch (TimeoutException e) {
            throw new AssertionError("Transaction timed out", e);
        }
    }
}
