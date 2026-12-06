package com.ananya.bank_system.repository;

import com.ananya.bank_system.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, String> {
}
