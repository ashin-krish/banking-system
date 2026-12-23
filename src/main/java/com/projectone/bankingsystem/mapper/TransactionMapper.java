package com.projectone.bankingsystem.mapper;

import com.projectone.bankingsystem.dto.TransactionResponseDto;
import com.projectone.bankingsystem.entity.Transaction;

public class TransactionMapper
{
    public static TransactionResponseDto toDto(Transaction transaction)
    {
        return new TransactionResponseDto(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getAccount().getId(),
                transaction.getTransferReference()

        );
    }
}
