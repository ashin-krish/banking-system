package com.projectone.bankingsystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class DepositRequestDto
{
    @NotNull
     @Min(value = 1)
   private Long accountId;

    @NotNull
     @DecimalMin(value = "0.01")
   private BigDecimal amount;

    public DepositRequestDto() {
    }

    public DepositRequestDto(Long accountId, BigDecimal amount) {
        this.accountId = accountId;
        this.amount = amount;
    }

    public @NotNull @Min(value = 1) Long getAccountId() {
        return accountId;
    }

    public void setAccountId(@NotNull @Min(value = 1) Long accountId) {
        this.accountId = accountId;
    }

    public @NotNull @DecimalMin(value = "0.01") BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(@NotNull @DecimalMin(value = "0.01") BigDecimal amount) {
        this.amount = amount;
    }
}
