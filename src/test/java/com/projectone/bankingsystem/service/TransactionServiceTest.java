/*
package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.TransactionResponseDto;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.exception.BankAccountNotFoundException;
import com.projectone.bankingsystem.exception.InvalidTransactionAmountException;
import com.projectone.bankingsystem.exception.TransactionNotFoundException;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.TransactionRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
    void addTransaction_WhenTransactionIsNull_ThrowsIllegalArgumentException()
    {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> transactionService.addTransaction(null));

        assertEquals("Transaction should not be null", exception.getMessage());
        verifyNoInteractions(transactionRepo, bankAccountRepo);
    }

    @Test
    void addTransaction_WhenAmountIsNull_ThrowsInvalidTransactionAmountException()
    {
        Transaction transaction = new Transaction();
        transaction.setAmount(null);

        assertThrows(InvalidTransactionAmountException.class,
                () -> transactionService.addTransaction(transaction));
        verifyNoInteractions(transactionRepo, bankAccountRepo);
    }

    @Test
    void addTransaction_WhenAmountIsNotPositive_ThrowsInvalidTransactionAmountException()
    {
        Transaction transaction = new Transaction();
        transaction.setAmount(BigDecimal.ZERO);

        assertThrows(InvalidTransactionAmountException.class,
                () -> transactionService.addTransaction(transaction));
        verifyNoInteractions(transactionRepo, bankAccountRepo);
    }

    @Test
    void addTransaction_WhenAmountIsNegative_ThrowsInvalidTransactionAmountException()
    {
        Transaction transaction = new Transaction();
        transaction.setAmount(new BigDecimal("-1"));

        assertThrows(InvalidTransactionAmountException.class,
                () -> transactionService.addTransaction(transaction));
        verifyNoInteractions(transactionRepo, bankAccountRepo);
    }

    @Test
    void addTransaction_WhenAccountIsNull_ThrowsBankAccountNotFoundException()
    {
        Transaction transaction = new Transaction();
        transaction.setAmount(BigDecimal.TEN);

        assertThrows(BankAccountNotFoundException.class,
                () -> transactionService.addTransaction(transaction));
        verifyNoInteractions(transactionRepo, bankAccountRepo);
    }

    @Test
    void addTransaction_WhenAccountIdIsNull_ThrowsBankAccountNotFoundException()
    {
        Transaction transaction = new Transaction();
        transaction.setAmount(BigDecimal.TEN);
        transaction.setAccount(new BankAccount());

        assertThrows(BankAccountNotFoundException.class,
                () -> transactionService.addTransaction(transaction));
        verifyNoInteractions(transactionRepo, bankAccountRepo);
    }

    @Test
    void addTransaction_WhenAccountDoesNotExist_ThrowsBankAccountNotFoundException()
    {
        BankAccount account = new BankAccount();
        account.setId(1L);
        Transaction transaction = new Transaction();
        transaction.setAmount(BigDecimal.TEN);
        transaction.setAccount(account);

        when(bankAccountRepo.existsById(1L)).thenReturn(false);

        assertThrows(BankAccountNotFoundException.class,
                () -> transactionService.addTransaction(transaction));
        verify(transactionRepo, never()).save(any(Transaction.class));
    }

    @Test
    void addTransaction_WhenRepositoryFails_PropagatesFailure()
    {
        BankAccount account = new BankAccount();
        account.setId(1L);
        Transaction transaction = new Transaction();
        transaction.setAmount(BigDecimal.TEN);
        transaction.setAccount(account);
        RuntimeException failure = new RuntimeException("Database connection failure");

        when(bankAccountRepo.existsById(1L)).thenReturn(true);
        when(transactionRepo.save(any(Transaction.class))).thenThrow(failure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> transactionService.addTransaction(transaction));

        assertEquals(failure, thrown);
    }

    @Test
    void getTransactionById_IfSuccess_Return_TransactionResponseDto()
    {
        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setAccount(new BankAccount());

        when(transactionRepo.findById(1L)).thenReturn(Optional.of(transaction));

        TransactionResponseDto dto = transactionService.getTransactionById(1L);

        assertEquals(1L, dto.getId());
        assertEquals(TransactionType.WITHDRAWAL, dto.getTransactionType());
    }

    @Test
    void getTransactionById_WhenTransactionDoesNotExist_ThrowsTransactionNotFoundException()
    {
        when(transactionRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class,
                () -> transactionService.getTransactionById(1L));
    }

    @Test
    void getAllTransaction_ifSuccess_return_ListOfTransactionResponseDto()
    {
        Transaction transaction = new Transaction();
        transaction.setAccount(new BankAccount());
        Transaction transaction1 = new Transaction();
        transaction1.setAccount(new BankAccount());
        Transaction transaction2 = new Transaction();
        transaction2.setAccount(new BankAccount());

        Pageable pageable = PageRequest.of(0, 10);
        when(transactionRepo.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(transaction, transaction1, transaction2), pageable, 3));

        Page<TransactionResponseDto> dtos = transactionService.getAllTransactions(pageable);
        assertNotNull(dtos);
        assertEquals(3, dtos.getContent().size());
    }

    @Test
    void getAllTransactions_WhenNoTransactionsExist_ReturnsEmptyPage()
    {
        Pageable pageable = PageRequest.of(0, 10);
        when(transactionRepo.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        Page<TransactionResponseDto> dtos = transactionService.getAllTransactions(pageable);

        assertNotNull(dtos);
        assertEquals(0, dtos.getContent().size());
    }

    @Test
    void getTransactionByAccountId_IFSuccess_Return_TransactionResponseDto()
    {
        BankAccount account = new BankAccount();
        account.setId(1L);

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        Transaction transaction1 = new Transaction();
        transaction1.setAccount(account);
        Transaction transaction2 = new Transaction();
        transaction2.setAccount(account);

        when(bankAccountRepo.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepo.findTransactionsByAccountId(1L)).thenReturn(List.of(transaction, transaction1, transaction2));

        List<TransactionResponseDto> dtos = transactionService.getTransactionsByAccountId(1L);

        assertNotNull(dtos);
        assertEquals(3,dtos.size());
        assertEquals(1L,dtos.getFirst().getAccountId());

    }

    @Test
    void getTransactionsByAccountId_WhenAccountDoesNotExist_ThrowsBankAccountNotFoundException()
    {
        when(bankAccountRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BankAccountNotFoundException.class,
                () -> transactionService.getTransactionsByAccountId(1L));
        verifyNoInteractions(transactionRepo);
    }

    @Test
    void getTransactionsByAccountId_WhenAccountHasNoTransactions_ReturnsEmptyList()
    {
        BankAccount account = new BankAccount();
        account.setId(1L);
        when(bankAccountRepo.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepo.findTransactionsByAccountId(1L)).thenReturn(List.of());

        List<TransactionResponseDto> dtos = transactionService.getTransactionsByAccountId(1L);

        assertNotNull(dtos);
        assertEquals(0, dtos.size());
    }

    @Test
    void getTransactionByType_WhenTypeIsNull_ThrowsIllegalArgumentException()
    {
        Pageable pageable = PageRequest.of(0, 10);

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactionByType(null, pageable));
        verifyNoInteractions(transactionRepo);
    }

    @Test
    void getTransactionByType_WhenTransactionsExist_ReturnsMatchingTransactions()
    {
        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        BankAccount account = new BankAccount();
        account.setId(1L);
        transaction.setAccount(account);
        Pageable pageable = PageRequest.of(0, 10);
        when(transactionRepo.getTransactionByTransactionType(TransactionType.DEPOSIT, pageable))
                .thenReturn(new PageImpl<>(List.of(transaction), pageable, 1));

        Page<TransactionResponseDto> dtos =
                transactionService.getTransactionByType(TransactionType.DEPOSIT, pageable);

        assertEquals(1, dtos.getContent().size());
        assertEquals(1L, dtos.getContent().getFirst().getId());
        assertEquals(TransactionType.DEPOSIT, dtos.getContent().getFirst().getTransactionType());
        assertEquals(1L, dtos.getContent().getFirst().getAccountId());
    }

    @Test
    void getTransactionByTypeAndAccountId_WhenAccountDoesNotExist_ThrowsBankAccountNotFoundException()
    {
        Pageable pageable = PageRequest.of(0, 10);
        when(bankAccountRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BankAccountNotFoundException.class,
                () -> transactionService.getTransactionByTypeAndAccountId(1L, TransactionType.DEPOSIT, pageable));
        verifyNoInteractions(transactionRepo);
    }

    @Test
    void getTransactionByTypeAndAccountId_WhenTypeIsNull_ThrowsIllegalArgumentException()
    {
        BankAccount account = new BankAccount();
        account.setId(1L);
        Pageable pageable = PageRequest.of(0, 10);
        when(bankAccountRepo.findById(1L)).thenReturn(Optional.of(account));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactionByTypeAndAccountId(1L, null, pageable));
        verifyNoInteractions(transactionRepo);
    }

    @Test
    void getTransactionByTypeAndAccountId_WhenTransactionsExist_ReturnsMatchingTransactions()
    {
        BankAccount account = new BankAccount();
        account.setId(1L);
        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setAccount(account);
        Pageable pageable = PageRequest.of(0, 10);
        when(bankAccountRepo.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepo.getTransactionByTransactionTypeAndAccountId(
                TransactionType.WITHDRAWAL, 1L, pageable))
                .thenReturn(new PageImpl<>(List.of(transaction), pageable, 1));

        Page<TransactionResponseDto> dtos =
                transactionService.getTransactionByTypeAndAccountId(1L, TransactionType.WITHDRAWAL, pageable);

        assertEquals(1, dtos.getContent().size());
        assertEquals(1L, dtos.getContent().getFirst().getAccountId());
        assertEquals(TransactionType.WITHDRAWAL, dtos.getContent().getFirst().getTransactionType());
        assertEquals(1, dtos.getTotalElements());
    }


}
*/
