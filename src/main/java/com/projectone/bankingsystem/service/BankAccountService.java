package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.BankAccountResponseDto;
import com.projectone.bankingsystem.dto.TransferResponseDto;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.Status;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.exception.*;
import com.projectone.bankingsystem.mapper.BankAccountMapper;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BankAccountService
{

    BankAccountRepo bankAccountRepo;
    CustomerRepo customerRepo;
    TransactionService transactionService;

    BankAccountService(BankAccountRepo bankAccountRepo,CustomerRepo customerRepo,TransactionService transactionService)
    {
        this.bankAccountRepo=bankAccountRepo;
        this.customerRepo = customerRepo;
        this.transactionService=transactionService;
    }

    private String generateTransactionReference()
    {

        String date = LocalDate.now().toString();
        String uniqueId = UUID.randomUUID()
                .toString()
                .substring(0,8)
                .toUpperCase();
        return "TXN-" + date + "-" + uniqueId;
    }



    @Transactional
    public BankAccount addBankAccount(Long customerId,BankAccount bankAccount)
    {
        Customer customer = customerRepo.findById(customerId).orElseThrow(() -> new CustomerNotFoundException("customer Does Not Exist"));

        if (!customer.isActive())
        {
            throw new InactiveCustomerException(" Customer is Inactive ");
        }

        customer.addBankAccount(bankAccount);

        return bankAccountRepo.save(bankAccount);

    }

    public BankAccountResponseDto getBankAccountById(Long id)
    {
        BankAccount account = bankAccountRepo.findById(id).orElseThrow(() ->
                new BankAccountNotFoundException(" Bank Account Does Not Exists "));

        return BankAccountMapper.toDto(account);

    }

    public List<BankAccountResponseDto> getAccountsByCustomerId(Long id)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() ->
            new CustomerNotFoundException(" Customer Does Not Exists "));

        List<BankAccount> bankAccounts = bankAccountRepo.getBankAccountByCustomerId(customer.getId());

        return bankAccounts.stream()
                .map(BankAccountMapper::toDto)
                .toList();
    }

    @Transactional
    public BankAccountResponseDto deposit(BigDecimal amount, Long accountId)
    {
        if (amount == null) {
            throw new InvalidTransactionAmountException("Amount cannot be null");
        }

        if(amount.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new InvalidTransactionAmountException("Deposit amount must be greater than zero");
        }

        BankAccount account = bankAccountRepo.getBankAccountWithLock(accountId).orElseThrow(() -> new BankAccountNotFoundException("Bank account not found"));

        account.setBalance(account.getBalance().add(amount));

        Transaction transaction = new Transaction();

        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setDescription("Cash deposit");
        account.addTransaction(transaction);

        transactionService.addTransaction(transaction);

        return BankAccountMapper.toDto(account);

    }


    @Transactional
    public BankAccountResponseDto withdraw(BigDecimal amount,Long id)
    {
        if(amount == null)
        {
            throw new InvalidTransactionAmountException("Amount Should Not Be Null");
        }

        if(amount.compareTo(BigDecimal.ZERO) <=0 )
        {
            throw new InvalidTransactionAmountException(
                    "Withdrawal amount must be greater than zero"
            );
        }

        BankAccount account = bankAccountRepo.getBankAccountWithLock(id).orElseThrow(() -> new BankAccountNotFoundException("Bank account Not Found"));

        if(amount.compareTo(account.getBalance()) > 0)
        {
            throw  new InsufficientBalanceException(" Insufficient Balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        Transaction transaction = new Transaction();

        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setDescription("Cash Withdraw");

        account.addTransaction(transaction);

        transactionService.addTransaction(transaction);


        return BankAccountMapper.toDto(account);
    }

    @Transactional
    public TransferResponseDto transferMoney(Long fromId, Long toId, BigDecimal amount)
    {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Account IDs cannot be null");
        }

        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                    "Cannot transfer money to the same account"
            );
        }

        if(amount == null || amount.compareTo(BigDecimal.ZERO) <=0)
        {
            throw new InvalidTransactionAmountException("Transfer amount must be greater than zero");
        }

        Long firstId = Math.min(fromId,toId);
        Long secondId = Math.max(fromId,toId);

        BankAccount firstAccount = bankAccountRepo.getBankAccountWithLock(firstId).orElseThrow(() -> new
                BankAccountNotFoundException("Bank Account Does Not Exist"));

        BankAccount secondAccount = bankAccountRepo.getBankAccountWithLock(secondId).orElseThrow(() -> new
                BankAccountNotFoundException("Bank Account Does Not Exist"));

       BankAccount fromAccount = fromId.equals(firstId) ? firstAccount : secondAccount;
       BankAccount toAccount = toId.equals(firstId) ? firstAccount : secondAccount;

        if (amount.compareTo(fromAccount.getBalance()) > 0)
        {
            throw new InsufficientBalanceException(" Insufficient Balance");
        }
        String transferReference = generateTransactionReference();

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        Transaction debitTransaction = new Transaction();
        debitTransaction.setAmount(amount);
        debitTransaction.setTransactionType(TransactionType.TRANSFER_DEBIT);
        debitTransaction.setDescription(" Transfer Debit ");
        debitTransaction.setTransferReference(transferReference);
        fromAccount.addTransaction(debitTransaction);
        transactionService.addTransaction(debitTransaction);

        toAccount.setBalance(toAccount.getBalance().add(amount));

        Transaction creditTransaction = new Transaction();

        creditTransaction.setAmount(amount);
        creditTransaction.setTransactionType(TransactionType.TRANSFER_CREDIT);
        creditTransaction.setDescription("Transfer Credit ");
        creditTransaction.setTransferReference(transferReference);
        toAccount.addTransaction(creditTransaction);
        transactionService.addTransaction(creditTransaction);

       return new TransferResponseDto(
                transferReference,
                fromId,
                toId,
                amount,
                Status.SUCCESS
        );

    }




}
