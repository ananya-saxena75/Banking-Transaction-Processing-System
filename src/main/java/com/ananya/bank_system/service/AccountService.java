
package com.ananya.bank_system.service;

import com.ananya.bank_system.entity.Account;
import com.ananya.bank_system.entity.Customer;
import com.ananya.bank_system.repository.AccountRepository;
import com.ananya.bank_system.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository,
                          CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    public Account createAccount(Long customerId, Account account) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        account.setCustomer(customer);
        Account savedAccount = accountRepository.save(account);

        String accountNumber = "ACC" + (10000 + savedAccount.getAccountId());

        savedAccount.setAccountNumber(accountNumber);

        return accountRepository.save(savedAccount);
    }

    public Optional<Account> getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }
}
