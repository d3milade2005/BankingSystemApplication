package com.bank.BankingSystemApplication.controller;


import com.bank.BankingSystemApplication.dto.AccountRequest;
import com.bank.BankingSystemApplication.dto.AccountResponse;
import com.bank.BankingSystemApplication.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.bank.BankingSystemApplication.entity.User;
import com.bank.BankingSystemApplication.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody AccountRequest request,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        AccountResponse response = accountService.createAccount(userId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getUserAccounts(Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        List<AccountResponse> accounts = accountService.getUserAccounts(userId);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccountDetails(
            @PathVariable String accountNumber,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        AccountResponse response = accountService.getAccountDetails(accountNumber, userId);
        return ResponseEntity.ok(response);
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.findByEmail(userDetails.getUsername());
        return user.getId();
    }

    @PostMapping("/deactivate")
    public ResponseEntity<String> deactivateAccount(@RequestParam("account") String accountNumber) {
        accountService.deactivateUserAccount(accountNumber);
        return ResponseEntity.ok("Account deactivated");
    }
}
