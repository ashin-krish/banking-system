package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.TransactionResponseDto;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.TransactionRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest
{
    @Mock
    TransactionRepo transactionRepo;

    @Mock
    BankAccountRepo bankAccountRepo;



    @InjectMocks
    TransactionService transactionService;





    @Test
    void addTransaction_IfSuccess_Return_TransactionResponse()
    {
        Transaction transaction = new Transaction();
        BankAccount account = new BankAccount();
        account.setId(1L);
        transaction.setAccount(account);
        transaction.setAmount(new BigDecimal("1000"));
        transaction.setTransactionType(TransactionType.DEPOSIT);

        when(transactionRepo.save(transaction)).thenReturn(transaction);
        when(bankAccountRepo.existsById(1L)).thenReturn(true);

        TransactionResponseDto dto = transactionService.addTransaction(transaction);

        assertEquals(1L,dto.getAccountId());
        assertEquals(TransactionType.DEPOSIT,dto.getTransactionType());
        assertEquals(new BigDecimal("1000"),dto.getAmount());
        verify(transactionRepo).save(any(Transaction.class));

    }

    @Test
    void getTransactionById_IfSuccess_Return_TransactionResponseDto()
    {
        Transaction transaction = new Transaction();
        transaction.set
    }

}
