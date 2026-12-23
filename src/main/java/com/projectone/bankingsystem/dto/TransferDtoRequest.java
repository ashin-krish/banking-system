package com.projectone.bankingsystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class TransferDtoRequest
{
    @NotNull
   private Long fromAccountId;

    @NotNull
   private Long toAccountId;

    @NotNull
    @DecimalMin(value = "0.01")
    @Positive
   private BigDecimal amount;

    public TransferDtoRequest() {
    }

    public TransferDtoRequest(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
    }

    public @NotNull Long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(@NotNull Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public @NotNull Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(@NotNull Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public @NotNull BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(@NotNull BigDecimal amount) {
        this.amount = amount;
    }
}
