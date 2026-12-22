package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.exception.BankAccountNotFoundException;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.InactiveCustomerException;
import com.projectone.bankingsystem.exception.InvalidTransactionAmountException;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.CustomerRepo;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BankAccountService
{

    BankAccountRepo bankAccountRepo;
    CustomerRepo customerRepo;

    BankAccountService(BankAccountRepo bankAccountRepo,CustomerRepo customerRepo)
    {
        this.bankAccountRepo=bankAccountRepo;
        this.customerRepo = customerRepo;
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

        BankAccount account = bankAccountRepo.findById(accountId).orElseThrow(() -> new BankAccountNotFoundException("Bank account not found"));

        if(amount.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new InvalidTransactionAmountException("Deposit amount must be greater than zero");
        }

        account.setBalance(account.getBalance().add(amount));

        return bankAccountRepo.save(account);

    }




}
