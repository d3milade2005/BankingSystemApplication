package com.bank.BankingSystemApplication.dto;

import com.bank.BankingSystemApplication.entity.Account.AccountType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequest {
    
    @NotNull(message = "Account type is required")
    private AccountType accountType;
    
    private String currency = "USD";
}
