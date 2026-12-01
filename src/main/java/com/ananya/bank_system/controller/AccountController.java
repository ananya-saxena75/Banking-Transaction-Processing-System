
package com.ananya.bank_system.controller;

import com.ananya.bank_system.entity.Account;
import com.ananya.bank_system.service.AccountService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/{customerId}")
    public Account createAccount(
            @PathVariable Long customerId,
            @RequestBody Account account) {

        return accountService.createAccount(customerId, account);
    }

    @GetMapping("/{accountNumber}")
    public Account getAccount(@PathVariable String accountNumber) {

        return accountService.getAccount(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));
    }
}
