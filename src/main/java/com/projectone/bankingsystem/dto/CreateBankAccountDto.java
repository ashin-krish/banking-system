package com.projectone.bankingsystem.dto;

import com.projectone.bankingsystem.enums.AccountType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CreateBankAccountDto
{
    @NotBlank
    @Pattern(regexp = "^[0-9]{12}$", message = "Account number must contain exactly 12 digit")
    private String accountNumber;

    public CreateBankAccountDto() {
    }

    @Enumerated(EnumType.STRING)
    @NotNull
    AccountType accountType;

    public @NotBlank @Pattern(regexp = "^[0-9]{12}$", message = "Account number must contain exactly 12 digit") String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(@NotBlank @Pattern(regexp = "^[0-9]{12}$", message = "Account number must contain exactly 12 digit") String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public @NotNull AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(@NotNull AccountType accountType) {
        this.accountType = accountType;
    }
}
