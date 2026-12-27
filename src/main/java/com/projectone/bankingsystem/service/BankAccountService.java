package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.*;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.Status;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.exception.*;
import com.projectone.bankingsystem.mapper.BankAccountMapper;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class BankAccountService
{

    BankAccountRepo bankAccountRepo;
    CustomerRepo customerRepo;
    TransactionService transactionService;

  public  BankAccountService(BankAccountRepo bankAccountRepo,CustomerRepo customerRepo,TransactionService transactionService)
    {
        this.bankAccountRepo=bankAccountRepo;
        this.customerRepo = customerRepo;
        this.transactionService=transactionService;
    }

    private String generateTransferReference()
    {
        return "TFR" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }



    @Transactional
    public BankAccountResponseDto addBankAccount(Long customerId,CreateBankAccountDto createBankAccountDto)
    {
        BankAccount bankAccount = BankAccountMapper.toEntity(createBankAccountDto);

        Customer customer = customerRepo.findById(customerId).orElseThrow(() -> new CustomerNotFoundException("customer Does Not Exist"));

        if (!customer.isActive())
        {
            throw new InactiveCustomerException(" Customer is Inactive ");
        }

        customer.addBankAccount(bankAccount);

        BankAccount savedAccount = bankAccountRepo.save(bankAccount);

        return BankAccountMapper.toDto(savedAccount);

    }

    public BankAccountResponseDto getBankAccountById(Long id)
    {
        BankAccount account = bankAccountRepo.findById(id).orElseThrow(() ->
                new BankAccountNotFoundException(" Bank Account Does Not Exists "));

        return BankAccountMapper.toDto(account);

    }

    public Page<BankAccountResponseDto> getAccountsByCustomerId(Long id, Pageable pageable)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() ->
            new CustomerNotFoundException(" Customer Does Not Exists "));

        Page<BankAccount> bankAccounts = bankAccountRepo.getBankAccountByCustomerId(customer.getId(),pageable);

        return bankAccounts.map(BankAccountMapper::toDto);
    }

    @Transactional
    public BankAccountResponseDto deposit(DepositRequestDto depositRequestDto)
    {
        if (depositRequestDto.getAmount() == null) {
            throw new InvalidTransactionAmountException("Amount cannot be null");
        }

        if(depositRequestDto.getAmount().compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new InvalidTransactionAmountException("Deposit amount must be greater than zero");
        }

        if (depositRequestDto.getAccountId() == null) {
            throw new IllegalArgumentException("Account ID cannot be null");
        }


        BankAccount account = bankAccountRepo.getBankAccountWithLock(depositRequestDto.getAccountId()).orElseThrow(() -> new BankAccountNotFoundException("Bank account not found"));

        account.setBalance(account.getBalance().add(depositRequestDto.getAmount()));

        Transaction transaction = new Transaction();

        transaction.setAmount(depositRequestDto.getAmount());
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setDescription("Cash deposit");
        account.addTransaction(transaction);

        transactionService.addTransaction(transaction);

        return BankAccountMapper.toDto(account);

    }


    @Transactional
    public BankAccountResponseDto withdraw(WithdrawalRequestDto withdrawalRequestDto)
    {
        if(withdrawalRequestDto.getAmount() == null)
        {
            throw new InvalidTransactionAmountException("Amount Should Not Be Null");
        }

        if(withdrawalRequestDto.getAmount().compareTo(BigDecimal.ZERO) <=0 )
        {
            throw new InvalidTransactionAmountException(
                    "Withdrawal amount must be greater than zero"
            );
        }

        if (withdrawalRequestDto.getAccountId() == null) {
            throw new IllegalArgumentException("Account ID cannot be null");
        }

        BankAccount account = bankAccountRepo.getBankAccountWithLock(withdrawalRequestDto.getAccountId()).orElseThrow(() -> new BankAccountNotFoundException("Bank account Not Found"));

        if(withdrawalRequestDto.getAmount().compareTo(account.getBalance()) > 0)
        {
            throw  new InsufficientBalanceException(" Insufficient Balance");
        }

        account.setBalance(account.getBalance().subtract(withdrawalRequestDto.getAmount()));
        Transaction transaction = new Transaction();

        transaction.setAmount(withdrawalRequestDto.getAmount());
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setDescription("Cash Withdraw");

        account.addTransaction(transaction);

        transactionService.addTransaction(transaction);


        return BankAccountMapper.toDto(account);
    }

    @Transactional
    public TransferResponseDto transferMoney(TransferDtoRequest transferDtoRequest)
    {
        if (transferDtoRequest.getFromAccountId() == null || transferDtoRequest.getToAccountId() == null) {
            throw new IllegalArgumentException("Account IDs cannot be null");
        }

        if (transferDtoRequest.getFromAccountId().equals(transferDtoRequest.getToAccountId())) {
            throw new IllegalArgumentException(
                    "Cannot transfer money to the same account"
            );
        }

        if(transferDtoRequest.getAmount() == null || transferDtoRequest.getAmount().compareTo(BigDecimal.ZERO) <=0)
        {
            throw new InvalidTransactionAmountException("Transfer amount must be greater than zero");
        }

        Long firstId = Math.min(transferDtoRequest.getFromAccountId(), transferDtoRequest.getToAccountId());
        Long secondId = Math.max(transferDtoRequest.getFromAccountId(), transferDtoRequest.getToAccountId());

        BankAccount firstAccount = bankAccountRepo.getBankAccountWithLock(firstId).orElseThrow(() -> new
                BankAccountNotFoundException("Bank Account Does Not Exist"));

        BankAccount secondAccount = bankAccountRepo.getBankAccountWithLock(secondId).orElseThrow(() -> new
                BankAccountNotFoundException("Bank Account Does Not Exist"));

       BankAccount fromAccount = transferDtoRequest.getFromAccountId().equals(firstId) ? firstAccount : secondAccount;
       BankAccount toAccount =  transferDtoRequest.getToAccountId().equals(firstId) ? firstAccount : secondAccount;

        if (transferDtoRequest.getAmount().compareTo(fromAccount.getBalance()) > 0)
        {
            throw new InsufficientBalanceException(" Insufficient Balance");
        }
        String transferReference = generateTransferReference();

        fromAccount.setBalance(fromAccount.getBalance().subtract(transferDtoRequest.getAmount()));
        Transaction debitTransaction = new Transaction();
        debitTransaction.setAmount(transferDtoRequest.getAmount());
        debitTransaction.setTransactionType(TransactionType.TRANSFER_DEBIT);
        debitTransaction.setDescription(" Transfer Debit ");
        debitTransaction.setTransferReference(transferReference);
        fromAccount.addTransaction(debitTransaction);
        transactionService.addTransaction(debitTransaction);

        toAccount.setBalance(toAccount.getBalance().add(transferDtoRequest.getAmount()));

        Transaction creditTransaction = new Transaction();

        creditTransaction.setAmount(transferDtoRequest.getAmount());
        creditTransaction.setTransactionType(TransactionType.TRANSFER_CREDIT);
        creditTransaction.setDescription("Transfer Credit ");
        creditTransaction.setTransferReference(transferReference);
        toAccount.addTransaction(creditTransaction);
        transactionService.addTransaction(creditTransaction);

       return new TransferResponseDto(
                transferReference,
                transferDtoRequest.getFromAccountId(),
                 transferDtoRequest.getToAccountId(),
                transferDtoRequest.getAmount(),
                Status.SUCCESS
        );

    }




}
