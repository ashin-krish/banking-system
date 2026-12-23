package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.BankAccountResponseDto;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.enums.AccountType;
import com.projectone.bankingsystem.mapper.BankAccountMapper;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith((MockitoExtension.class))
public class BankServiceTest
{
    @Mock
    BankAccountRepo bankAccountRepo;

    @InjectMocks
    BankAccountService bankAccountService;

    @Test
    void testBankAccountById()
    {
        BankAccount bankAccount = new BankAccount();

        bankAccount.setId(1L);
        bankAccount.setBalance(new BigDecimal("1000"));
        bankAccount.setAccountNumber("acc-009");
        bankAccount.setAccountType(AccountType.CURRENT);


        when(bankAccountRepo.findById(1L)).thenReturn(Optional.of(bankAccount));

        BankAccountResponseDto dto = bankAccountService.getBankAccountById(1L);

        assertNotNull(dto);
        assertEquals(1L,dto.getId());
        assertEquals(new BigDecimal("1000"),dto.getBalance());

    }




}
