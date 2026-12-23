package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.TransferResponseDto;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.Status;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.exception.*;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    public String generateTransactionReference()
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

    public BankAccount getBankAccountById(Long id)
    {
        return bankAccountRepo.findById(id).orElseThrow(() ->
                new BankAccountNotFoundException(" Bank Account Does Not Exists "));

    }

    public List<BankAccount> getAccountsByCustomerId(Long id)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() ->
            new CustomerNotFoundException(" Customer Does Not Exists "));

        return bankAccountRepo.getBankAccountByCustomerId(customer.getId());

    }

    @Transactional
    public BankAccount deposit(BigDecimal amount, Long accountId)
    {
        if (amount == null) {
            throw new InvalidTransactionAmountException("Amount cannot be null");
        }

        BankAccount account = bankAccountRepo.getBankAccountWithLock(accountId).orElseThrow(() -> new BankAccountNotFoundException("Bank account not found"));

        if(amount.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new InvalidTransactionAmountException("Deposit amount must be greater than zero");
        }

        account.setBalance(account.getBalance().add(amount));

        Transaction transaction = new Transaction();

        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setDescription("Cash deposit");
        account.addTransaction(transaction);

        transactionService.addTransaction(transaction);

        return bankAccountRepo.save(account);

    }


    @Transactional
    public BankAccount withdraw(BigDecimal amount,Long id)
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



        return bankAccountRepo.save(account);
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
                creditTransaction.getTransactionReference(),
                fromId,
                toId,
                amount,
                Status.SUCCESS
        );

    }




}
