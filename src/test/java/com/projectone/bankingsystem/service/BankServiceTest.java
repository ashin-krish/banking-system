/*
package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.BankAccountResponseDto;
import com.projectone.bankingsystem.dto.TransferResponseDto;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.AccountType;
import com.projectone.bankingsystem.enums.Status;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.exception.*;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BankServiceTest {
    @Mock
    BankAccountRepo bankAccountRepo;

    @Mock
    CustomerRepo customerRepo;

    @Mock
    TransactionService transactionService;


    @InjectMocks
    BankAccountService bankAccountService;

    @InjectMocks
    CustomerService customerService;


    @Test
    void getBankAccountById_WhenAccountExists_ReturnsDto() {
        BankAccount bankAccount = new BankAccount();

        bankAccount.setId(1L);
        bankAccount.setBalance(new BigDecimal("1000"));
        bankAccount.setAccountNumber("acc-009");
        bankAccount.setAccountType(AccountType.CURRENT);


        when(bankAccountRepo.findById(1L)).thenReturn(Optional.of(bankAccount));

        BankAccountResponseDto dto = bankAccountService.getBankAccountById(1L);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        assertEquals(new BigDecimal("1000"), dto.getBalance());

    }

    @Test
    void getBankAccountById_WhenAccountDoesNotExist_ThrowsException() {
        when(bankAccountRepo.findById(1L)).thenReturn(Optional.empty());


        assertThrows(BankAccountNotFoundException.class, () -> bankAccountService.getBankAccountById(1L)
        );

    }

    @Test
    void addBankAccount_IfSuccess_ReturnsDto() {
        BankAccount bankAccount = new BankAccount();

        bankAccount.setAccountType(AccountType.SAVINGS);
        bankAccount.setAccountNumber("Acc-009");
        bankAccount.setBalance(new BigDecimal("1000"));
        bankAccount.setId(1L);

        Customer customer = new Customer("Ash", "krish", "ashin@gmail.com",
                LocalDate.of(2024, 12, 18));

        customer.setId(1L);

        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        when(bankAccountRepo.save(bankAccount)).thenReturn(bankAccount);

        BankAccountResponseDto dto = bankAccountService.addBankAccount(1L, bankAccount);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        assertEquals("Acc-009", dto.getAccountNumber());
        assertEquals(new BigDecimal("1000"), dto.getBalance());
        assertEquals(AccountType.SAVINGS, dto.getAccountType());


    }

    @Test
    void addBankAccount_WhenCustomerDoesNotExist_ThrowsCustomerNotFoundException() {
        when(customerRepo.findById(1L)).thenReturn(Optional.empty());

        BankAccount bankAccount = new BankAccount();

        assertThrows(CustomerNotFoundException.class, () -> bankAccountService.addBankAccount(1L, bankAccount));

    }

    @Test
   void addBankAccount_WhenCustomerIsInActive_ThrowsInActiveCustomerException()
    {

        Customer customer = new Customer();
        BankAccount bankAccount = new BankAccount();

        customer.setActive(false);
        customer.setId(1L);
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));


        assertThrows(InactiveCustomerException.class,() ->
                bankAccountService.addBankAccount(1L,bankAccount));

    }

    @Test
    void getAllAccountByCustomerId_IfSuccess_Return_ListOfBankAccountResponseDto()
    {
        Customer customer = new Customer();

        customer.setId(1L);

        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        BankAccount bankAccount1 = new BankAccount();
        BankAccount bankAccount2 = new BankAccount();
        BankAccount bankAccount3 = new BankAccount();
        bankAccount1.setId(1L);
        bankAccount1.setCustomer(customer);
        bankAccount2.setId(2L);
        bankAccount2.setCustomer(customer);
        bankAccount3.setId(3L);
        bankAccount3.setCustomer(customer);

        when(bankAccountRepo.getBankAccountByCustomerId(1L)).thenReturn(List.of(bankAccount1,bankAccount2,bankAccount3));

       List<BankAccountResponseDto> dtos = bankAccountService.getAccountsByCustomerId(1L);


        assertNotNull(dtos);
       assertEquals(3,dtos.size());
       assertEquals(1L,dtos.getFirst().getId());
       assertEquals(2L,dtos.get(1).getId());
       assertEquals(3L,dtos.get(2).getId());


    }

    @Test
    void getAccountByCustomerId_whenCustomerDoesNotExist_ThrowCustomerDoesNotFoundException()
    {

        when(customerRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,() ->
                bankAccountService.getAccountsByCustomerId(1L));

    }

    @Test
    void  depositMoney_WhenAccountDoesNotExist_ThrowBankAccountNotFoundExist()
    {
        when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.empty());

        assertThrows(BankAccountNotFoundException.class,() ->
                bankAccountService.deposit(new BigDecimal("23"),1L));


    }


    @Test
    void depositMoney_IfSuccess_Return_BankAccountResponseDto()
    {
        BankAccount bankAccount = new BankAccount();
        bankAccount.setBalance(new BigDecimal("1000"));
        bankAccount.setId(1L);

        when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.of(bankAccount));

        BankAccountResponseDto dto = bankAccountService.deposit(new BigDecimal("1000"),1L);

        assertNotNull(dto);
        assertEquals(new BigDecimal("2000"),dto.getBalance());
        verify(transactionService).addTransaction(any(Transaction.class));

    }

    @Test
    void depositMoney_WhenAccountIdIsNull_ThrowsIllegalArgumentException()
    {


        assertThrows(IllegalArgumentException.class,() ->
                bankAccountService.deposit(new BigDecimal("900"),null));

    }

    @Test
    void depositMoney_whenAmountIsNull_ThrowsInvalidTransactionException()
    {
        assertThrows(InvalidTransactionAmountException.class,() ->
                bankAccountService.deposit(null,1L));

    }

    @Test
    void depositMoney_WhenAmountIsNegative_ThrowsInvalidTransactionException()
    {
        assertThrows(InvalidTransactionAmountException.class,() ->
                bankAccountService.deposit(new BigDecimal("-1"),1L));
    }

    @Test
    void withDrawMoney_IfSuccess_Return_BankResponseDto()
    {
     BankAccount bankAccount = new BankAccount();
     bankAccount.setId(1L);
     bankAccount.setBalance(new BigDecimal("1000"));

     when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.of(bankAccount));

     BankAccountResponseDto dto = bankAccountService.withdraw(new BigDecimal("500"),1L);

     assertNotNull(dto);
     assertEquals(new BigDecimal("500"),dto.getBalance());
     verify(transactionService).addTransaction(any(Transaction.class));
    }

    @Test
    void withDrawMoney_WhenAccountIdIsNull_ThrowsIllegalArgumentException()
    {

        assertThrows(IllegalArgumentException.class,() ->
                bankAccountService.withdraw(new BigDecimal("900"),null));

    }

    @Test
    void withDrawMoney_whenAmountIsNull_ThrowsInvalidTransactionException()
    {
        assertThrows(InvalidTransactionAmountException.class,() ->
                bankAccountService.withdraw(null,1L));

    }

    @Test
    void withDrawMoney_WhenAmountIsNegative_ThrowsInvalidTransactionException()
    {
        assertThrows(InvalidTransactionAmountException.class,() ->
                bankAccountService.withdraw(new BigDecimal("-1"),1L));
    }

    @Test
    void withDrawn_WhenAmountIsHigherThanBalance_throwsInsufficientBalance()
    {
        BankAccount bankAccount = new BankAccount();

        bankAccount.setBalance(new BigDecimal("1000"));
        bankAccount.setId(1L);

        when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.of(bankAccount));

        assertThrows(InsufficientBalanceException.class,() ->
                bankAccountService.withdraw(new BigDecimal("20000"),1L));
        verify(transactionService, never())
                .addTransaction(any(Transaction.class));
    }


    @Test
    void  withDrawMoney_WhenAccountDoesNotExist_ThrowBankAccountNotFoundExist()
    {
        when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.empty());

        assertThrows(BankAccountNotFoundException.class,() ->
                bankAccountService.withdraw(new BigDecimal("23"),1L));


    }

    @Test
    void transferMoney_WhenFromAccountIdIsNull_ThrowsIllegalArgumentException()
    {

        assertThrows(IllegalArgumentException.class,() ->
                bankAccountService.transferMoney(null,2L,new BigDecimal("1000")));

    }

    @Test
    void transferMoney_WhenToAccountIdIsNull_ThrowsIllegalArgumentException()
    {

        assertThrows(IllegalArgumentException.class,() ->
                bankAccountService.transferMoney(2L,null,new BigDecimal("1000")));

    }

    @Test
    void transferMoney_WhenFromAccountDoesNotExist_ThrowsBankAccountNotFoundException()
    {


            when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.empty());


        assertThrows(BankAccountNotFoundException.class,() ->
                bankAccountService.transferMoney(1L,2L,new BigDecimal("1000")));

    }

    @Test
    void transferMoney_WhenToAccountDoesNotExist_ThrowsBankAccountNotFoundException()
    {
        BankAccount fromAccount = new BankAccount();
        fromAccount.setId(1L);

        when(bankAccountRepo.getBankAccountWithLock(2L)).thenReturn(Optional.empty());
        when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.of(fromAccount));

        assertThrows(BankAccountNotFoundException.class,() ->
                bankAccountService.transferMoney(1L,2L,new BigDecimal("1000")));

    }


    @Test
    void transferMoney_WhenBothToAndFromAccountAreSame_ThrowsIllegalArgumentException()
    {

        assertThrows(IllegalArgumentException.class,() ->
                bankAccountService.transferMoney(2L,2L,new BigDecimal("1000")));

    }

    @Test
    void transferMoney_WhenAmountIsNegative_InvalidTransactionException()
    {

        assertThrows(InvalidTransactionAmountException.class,() ->
                bankAccountService.transferMoney(2L,3L,new BigDecimal("-1")));

    }

    @Test
    void transferMoney_WhenAmountIsHigherThanBalance_throwsInsufficientBalance()
    {
        BankAccount fromAccount = new BankAccount();
        BankAccount toAccount = new BankAccount();

        fromAccount.setBalance(new BigDecimal("1000"));
        fromAccount.setId(1L);
        toAccount.setId(2L);


        when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.of(fromAccount));
        when(bankAccountRepo.getBankAccountWithLock(2L)).thenReturn(Optional.of(toAccount));

        assertThrows(InsufficientBalanceException.class,() ->
                bankAccountService.transferMoney(fromAccount.getId(),2L,new BigDecimal("30000")));
    }

    @Test
    void transferMoney_IfSuccess_return_BankResponseDto()
    {
        BankAccount fromAccount = new BankAccount();
        fromAccount.setId(1L);
        fromAccount.setBalance(new BigDecimal("1000"));
        BankAccount toAccount = new BankAccount();
        toAccount.setId(2L);
        toAccount.setBalance(new BigDecimal("1000"));

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

        when(bankAccountRepo.getBankAccountWithLock(1L)).thenReturn(Optional.of(fromAccount));
        when(bankAccountRepo.getBankAccountWithLock(2L)).thenReturn(Optional.of(toAccount));

        TransferResponseDto dto = bankAccountService.transferMoney(1L,2L,new BigDecimal("500"));

        assertNotNull(dto);
        assertEquals(new BigDecimal("500"),dto.getAmount());
        assertEquals(1L,dto.getFromAccountId());
        assertEquals(2L,dto.getToAccountId());
        assertEquals(Status.SUCCESS,dto.getStatus());
        assertEquals(new BigDecimal("500"), fromAccount.getBalance());
        assertEquals(new BigDecimal("1500"), toAccount.getBalance());
        verify(transactionService,times(2)).addTransaction(captor.capture());

        List<Transaction> transactions = captor.getAllValues();

        Transaction debitTransaction = transactions.getFirst();
        Transaction creditTransaction = transactions.get(1);

        assertEquals(TransactionType.TRANSFER_DEBIT,debitTransaction.getTransactionType());
        assertEquals(TransactionType.TRANSFER_CREDIT,creditTransaction.getTransactionType());
        assertEquals(new BigDecimal("500"),debitTransaction.getAmount());
        assertEquals(new BigDecimal("500"),creditTransaction.getAmount());


    }


    @Test
    void getBankAccountById_WhenRepositoryThrowsException_ThrowsRuntimeException()
    {
        when(bankAccountRepo.findById(1L)).thenThrow(new RuntimeException("Database Connection Failure"));

        assertThrows(RuntimeException.class,() ->bankAccountService.getBankAccountById(1L));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0","-1","-90"})
    void testDeposit(String amount)
    {
       BigDecimal depositAmount = new BigDecimal(amount);

       assertThrows(InvalidTransactionAmountException.class,() ->
              bankAccountService.deposit(depositAmount,1L) );

    }


    @ParameterizedTest
    @CsvSource({"1,2,100",
            "1,2,500",
            "2,3,1000"})
    void checkTestUsingCsvSource(Long fromId,Long toId,String amount)
    {
        BigDecimal money = new BigDecimal(amount);

        BankAccount fromAccount = new BankAccount();
        BankAccount toAccount = new BankAccount();

        fromAccount.setId(fromId);
        toAccount.setId(toId);
        fromAccount.setBalance(new BigDecimal("1000"));
        toAccount.setBalance(new BigDecimal("1000"));

        when(bankAccountRepo.getBankAccountWithLock(fromId)).thenReturn(Optional.of(fromAccount));
        when(bankAccountRepo.getBankAccountWithLock(toId)).thenReturn(Optional.of(toAccount));

        TransferResponseDto dto = bankAccountService.transferMoney(fromId,toId,money);

        assertEquals(fromId,dto.getFromAccountId());
        assertEquals(toId,dto.getToAccountId());
        assertEquals(fromAccount.getBalance(),new BigDecimal("1000").subtract(money));
        assertEquals(toAccount.getBalance(),new BigDecimal("1000").add(money));
        assertEquals(Status.SUCCESS,dto.getStatus());

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

        verify(transactionService,times(2)).addTransaction(captor.capture());

        List<Transaction> transactions = captor.getAllValues();


        Transaction debt = transactions.getFirst();
        Transaction cred = transactions.get(1);

        assertEquals(TransactionType.TRANSFER_DEBIT,debt.getTransactionType());
        assertEquals(TransactionType.TRANSFER_CREDIT,cred.getTransactionType());
        assertEquals(money, debt.getAmount());
        assertEquals(money, cred.getAmount());

        assertEquals(fromAccount, debt.getAccount());
        assertEquals(toAccount, cred.getAccount());




    }

    @ParameterizedTest
    @MethodSource("provideAccount")
    void testMethodSource(BankAccount account)
    {
        when(bankAccountRepo.findById(account.getId())).thenReturn(Optional.of(account));

        BankAccountResponseDto dto = bankAccountService.getBankAccountById(account.getId());

        assertEquals(dto.getId(),account.getId());


    }

   static Stream<BankAccount>  provideAccount()
    {
        BankAccount account1 = new BankAccount();
        account1.setId(1L);
        account1.setBalance(new BigDecimal("1000"));

        BankAccount account2 = new BankAccount();
        account2.setId(2L);
        account2.setBalance(new BigDecimal("2000"));

        return Stream.of(account1,account2);

    }





}
*/
