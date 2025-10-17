package com.bank.BankingSystemApplication.controller;


import com.bank.BankingSystemApplication.dto.TransactionResponse;
import com.bank.BankingSystemApplication.dto.TransferRequest;
import com.bank.BankingSystemApplication.entity.User;
import com.bank.BankingSystemApplication.service.TransactionService;
import com.bank.BankingSystemApplication.service.UserService;
import com.bank.BankingSystemApplication.dto.TransactionResponse;
import com.bank.BankingSystemApplication.dto.TransferRequest;
import com.bank.BankingSystemApplication.entity.User;
import com.bank.BankingSystemApplication.service.TransactionService;
import com.bank.BankingSystemApplication.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request, Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        TransactionResponse response = transactionService.transfer(request, userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        TransactionResponse response = transactionService.deposit(accountNumber, amount, userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        TransactionResponse response = transactionService.withdraw(accountNumber, amount, userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(
            @PathVariable String accountNumber,
            Authentication authentication) {

        Long userId = getUserIdFromAuth(authentication);
        List<TransactionResponse> transactions = transactionService.getAccountTransactions(accountNumber, userId);
        return ResponseEntity.ok(transactions);
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.findByEmail(userDetails.getUsername());
        return user.getId();
    }
}
