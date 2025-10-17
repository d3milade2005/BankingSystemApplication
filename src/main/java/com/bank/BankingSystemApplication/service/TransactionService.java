package com.bank.BankingSystemApplication.service;

import com.bank.BankingSystemApplication.dto.TransactionResponse;
import com.bank.BankingSystemApplication.dto.TransferRequest;
import com.bank.BankingSystemApplication.entity.Account;
import com.bank.BankingSystemApplication.entity.Transaction;
import com.bank.BankingSystemApplication.exception.InsufficientFundsException;
import com.bank.BankingSystemApplication.exception.InvalidTransactionException;
import com.bank.BankingSystemApplication.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    
    @Transactional
    public TransactionResponse transfer(TransferRequest request, Long userId) {
        Account sourceAccount = accountService.findByAccountNumber(request.getSourceAccountNumber());
        Account destinationAccount = accountService.findByAccountNumber(request.getDestinationAccountNumber());
        
        if (!sourceAccount.getUser().getId().equals(userId)) {
            throw new InvalidTransactionException("You can only transfer from your own accounts");
        }
        
        if (sourceAccount.getAccountNumber().equals(destinationAccount.getAccountNumber())) {
            throw new InvalidTransactionException("Cannot transfer to the same account");
        }
        
        if (!sourceAccount.isActive()) {
            throw new InvalidTransactionException("Your account is inactive");
        }

        if (!destinationAccount.isActive()) {
            throw new InvalidTransactionException("The account you are about to send to is inactive");
        }
        
        if (sourceAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds in source account");
        }

        Transaction transaction = new Transaction(
                generateTransactionReference(),
                request.getAmount(),
                Transaction.TransactionType.TRANSFER,
                Transaction.TransactionStatus.PENDING,
                request.getDescription()
        );
        transaction.setSourceAccount(sourceAccount);
        transaction.setDestinationAccount(destinationAccount);
        
        try {
            BigDecimal newSourceBalance = sourceAccount.getBalance().subtract(request.getAmount());
            BigDecimal newDestBalance = destinationAccount.getBalance().add(request.getAmount());
            
            accountService.updateBalance(sourceAccount, newSourceBalance);
            accountService.updateBalance(destinationAccount, newDestBalance);
            
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transaction.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            throw new InvalidTransactionException("Transaction failed: " + e.getMessage());
        }
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return TransactionResponse.fromEntity(savedTransaction);
    }
    
    @Transactional
    public TransactionResponse deposit(String accountNumber, BigDecimal amount, Long userId) {
        Account account = accountService.findByAccountNumber(accountNumber);
        
        if (!account.getUser().getId().equals(userId)) {
            throw new InvalidTransactionException("You can only deposit to your own accounts");
        }
        
        if (!account.isActive()) {
            throw new InvalidTransactionException("Account is inactive");
        }
        Transaction transaction = new Transaction(
                generateTransactionReference(),
                amount,
                Transaction.TransactionType.DEPOSIT,
                Transaction.TransactionStatus.PENDING,
                "Deposit to account"
        );
        transaction.setDestinationAccount(account);
        
        try {
            BigDecimal newBalance = account.getBalance().add(amount);
            accountService.updateBalance(account, newBalance);
            
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transaction.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            throw new InvalidTransactionException("Deposit failed: " + e.getMessage());
        }
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return TransactionResponse.fromEntity(savedTransaction);
    }
    
    @Transactional
    public TransactionResponse withdraw(String accountNumber, BigDecimal amount, Long userId) {
        Account account = accountService.findByAccountNumber(accountNumber);
        
        if (!account.getUser().getId().equals(userId)) {
            throw new InvalidTransactionException("You can only withdraw from your own accounts");
        }
        
        if (!account.isActive()) {
            throw new InvalidTransactionException("Account is inactive");
        }
        
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds");
        }
        
        Transaction transaction = new Transaction(
                generateTransactionReference(),
                amount,
                Transaction.TransactionType.WITHDRAWAL,
                Transaction.TransactionStatus.PENDING,
                "Withdrawal from account"
        );
        transaction.setSourceAccount(account);
        
        try {
            BigDecimal newBalance = account.getBalance().subtract(amount);
            accountService.updateBalance(account, newBalance);
            
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transaction.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            throw new InvalidTransactionException("Withdrawal failed: " + e.getMessage());
        }
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return TransactionResponse.fromEntity(savedTransaction);
    }
    
    public List<TransactionResponse> getAccountTransactions(String accountNumber, Long userId) {
        Account account = accountService.findByAccountNumber(accountNumber);
        
        if (!account.getUser().getId().equals(userId)) {
            throw new InvalidTransactionException("You can only view transactions for your own accounts");
        }
        
        List<Transaction> transactions = transactionRepository.findByAccount(account);
        
        return transactions.stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    private String generateTransactionReference() {
        return "TXN-" + UUID.randomUUID().toString().toUpperCase().substring(0, 12);
    }
}
