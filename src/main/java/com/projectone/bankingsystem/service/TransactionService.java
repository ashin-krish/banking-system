package com.projectone.bankingsystem.service;


import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.exception.BankAccountNotFoundException;
import com.projectone.bankingsystem.exception.InvalidTransactionAmountException;
import com.projectone.bankingsystem.exception.TransactionNotFoundException;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.TransactionRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService
{
    TransactionRepo transactionRepo;
    BankAccountRepo bankAccountRepo;

    TransactionService(TransactionRepo transactionRepo,BankAccountRepo bankAccountRepo)
    {
        this.transactionRepo=transactionRepo;
        this.bankAccountRepo=bankAccountRepo;

    }

    @Transactional()
    public Transaction addTransaction(Transaction transaction)
    {
        if(transaction == null)
        {
            throw new IllegalArgumentException("Transaction should not be null");
        }

        if(transaction.getAmount() == null ||
        transaction.getAmount().compareTo(BigDecimal.ZERO) <=0
        )
        {
            throw new InvalidTransactionAmountException("Transaction Amount must be greater than zero");
        }

        if(transaction.getAccount() == null ||
                transaction.getAccount().getId() == null ||
        !bankAccountRepo.existsById(transaction.getAccount().getId()))
        {
            throw new BankAccountNotFoundException(" Bank Account Not Found ");
        }

        transaction.setTransactionReference(generateTransactionReference());

        return transactionRepo.save(transaction);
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

    private String generateTransferReference()
    {
        return "TFR" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }


    public Transaction getTransactionById(Long id)
    {
       return transactionRepo.findById(id).orElseThrow(() -> new TransactionNotFoundException(" Transaction Not Found "));

    }

    public List<Transaction> getAllTransactions()
    {
        return transactionRepo.findAll();
    }

    public List<Transaction> getTransactionsByAccountId(Long accountId)
    {
        bankAccountRepo.findById(accountId).orElseThrow(() -> new
                BankAccountNotFoundException(" Bank Account Not Found "));

        return transactionRepo.findTransactionsByAccountId(accountId);
    }

public List<Transaction> getTransactionByType(TransactionType transactionType)
{
    if(transactionType == null)
    {
        throw new IllegalArgumentException(" Transaction type should not be empty ");
    }

    return transactionRepo.getTransactionByTransactionType(transactionType);
}

public List<Transaction> getTransactionByTypeAndAccountId(Long accountId,TransactionType transactionType)
{
    bankAccountRepo.findById(accountId).orElseThrow(() -> new BankAccountNotFoundException("BankAccount Not Found "));

    if(transactionType == null)
    {
        throw new IllegalArgumentException(" Transaction Type should not be null ");
    }

    return transactionRepo.getTransactionByTransactionTypeAndAccountId(transactionType,accountId);

}






}
