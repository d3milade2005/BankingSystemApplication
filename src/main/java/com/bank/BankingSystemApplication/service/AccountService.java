package com.bank.BankingSystemApplication.service;

import com.bank.BankingSystemApplication.dto.AccountRequest;
import com.bank.BankingSystemApplication.dto.AccountResponse;
import com.bank.BankingSystemApplication.entity.Account;
import com.bank.BankingSystemApplication.entity.User;
import com.bank.BankingSystemApplication.exception.ResourceNotFoundException;
import com.bank.BankingSystemApplication.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class  AccountService {
    
    private final AccountRepository accountRepository;
    private final UserService userService;
    
    @Transactional
    public AccountResponse createAccount(Long userId, AccountRequest request) {
        User user = userService.findById(userId);

        String accountNumber = generateAccountNumber();

        Account account = new Account(
                accountNumber,
                request.getAccountType(),
                BigDecimal.ZERO,
                request.getCurrency() != null ? request.getCurrency() : "USD",
                user,
                true
        );
        
        Account savedAccount = accountRepository.save(account);
        return AccountResponse.fromEntity(savedAccount);
    }
    
    public List<AccountResponse> getUserAccounts(Long userId) {
        User user = userService.findById(userId);

        List<Account> accounts = accountRepository.findByUserAndActiveTrue(user);
        
        return accounts.stream()
                .map(AccountResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    public Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }
    
    public AccountResponse getAccountDetails(String accountNumber, Long userId) {
        Account account = findByAccountNumber(accountNumber);
        
        if (!account.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Account not found");
        }
        
        return AccountResponse.fromEntity(account);
    }
    
    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = String.format("%010d", new Random().nextInt(1000000000));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        
        return accountNumber;
    }

    public void deactivateUserAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        account.setActive(false);
        accountRepository.save(account);
    }
    
    @Transactional
    public void updateBalance(Account account, BigDecimal newBalance) {
        account.setBalance(newBalance);
        accountRepository.save(account);
    }
}
