package com.projectone.bankingsystem.dto;

import com.projectone.bankingsystem.enums.Status;

import java.math.BigDecimal;

public class TransferResponseDto
{
    private String transferReference;

    private Long fromAccountId;

    private Long toAccountId;

    private BigDecimal amount;

   private Status status;

    public TransferResponseDto(String transferReference, Long fromAccountId, Long toAccountId, BigDecimal amount, Status status) {
        this.transferReference = transferReference;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.status = status;
    }

    public TransferResponseDto() {
    }

    public String getTransferReference() {
        return transferReference;
    }

    public void setTransferReference(String transferReference) {
        this.transferReference = transferReference;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
