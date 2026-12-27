package com.projectone.bankingsystem.mapper;

import com.projectone.bankingsystem.dto.BankAccountResponseDto;
import com.projectone.bankingsystem.dto.CreateBankAccountDto;
import com.projectone.bankingsystem.entity.BankAccount;

public class BankAccountMapper
{
    public static BankAccountResponseDto toDto(BankAccount account) {
        return new BankAccountResponseDto(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getCreatedAt()
        );
    }

    public static BankAccount toEntity(CreateBankAccountDto createBankAccountDto)
    {
        return new BankAccount(createBankAccountDto.getAccountType(),createBankAccountDto.getAccountNumber());

    }
}
