package com.projectone.bankingsystem.dto;

import java.math.BigDecimal;

public class TransferResponseDto
{
    private String transactionReference;

    private Long fromAccountId;

    private Long toAccountId;

    private BigDecimal amount;



}
