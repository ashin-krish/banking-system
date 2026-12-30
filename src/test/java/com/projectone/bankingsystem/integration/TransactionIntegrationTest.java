package com.projectone.bankingsystem.integration;

import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.AccountType;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.repository.CustomerRepo;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.TransactionRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransactionIntegrationTest
{
    @Autowired
    MockMvc mockMvc;

    @Autowired
    CustomerRepo customerRepo;

    @Autowired
    BankAccountRepo bankAccountRepo;

    @Autowired
    TransactionRepo transactionRepo;

    private BankAccount account;
    private Transaction deposit;

    @BeforeEach
    void setUp()
    {
        transactionRepo.deleteAll();
        bankAccountRepo.deleteAll();
        customerRepo.deleteAll();

        Customer customer = customerRepo.save(new Customer(
                "Ashin",
                "Krish",
                "ashin.transaction.integration@example.com",
                LocalDate.of(2000, 4, 12)
        ));

        account = new BankAccount(AccountType.SAVINGS, "123456789012");
        customer.addBankAccount(account);
        account = bankAccountRepo.saveAndFlush(account);

        deposit = saveTransaction(TransactionType.DEPOSIT, "125.50", "Cash deposit");
        saveTransaction(TransactionType.WITHDRAWAL, "25.50", "ATM withdrawal");
    }

    @Test
    void getTransactionById_WhenSuccessful_ReturnsTransaction() throws Exception
    {
        mockMvc.perform(get("/api/transaction/getTransactionById/id/" + deposit.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(deposit.getId()))
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(125.50))
                .andExpect(jsonPath("$.description").value("Cash deposit"))
                .andExpect(jsonPath("$.accountId").value(account.getId()));
    }

    @Test
    void getAllTransactions_WhenSuccessful_ReturnsPersistedTransactions() throws Exception
    {
        mockMvc.perform(get("/api/transaction/getAllTransaction")
                        .param("page", "0")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.content[1].transactionType").value("WITHDRAWAL"));
    }

    @Test
    void getTransactionsByAccountId_WhenSuccessful_ReturnsAccountTransactions() throws Exception
    {
        mockMvc.perform(get("/api/transaction/getTransactionsByAccountId/" + account.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].accountId").value(account.getId()))
                .andExpect(jsonPath("$[1].accountId").value(account.getId()));
    }

    @Test
    void getTransactionsByType_WhenSuccessful_ReturnsMatchingTransactions() throws Exception
    {
        mockMvc.perform(get("/api/transaction/getAllByTransactionType")
                        .param("transactionType", "DEPOSIT")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.content[0].amount").value(125.50));
    }

    @Test
    void getTransactionsByTypeAndAccountId_WhenSuccessful_ReturnsMatchingAccountTransactions() throws Exception
    {
        mockMvc.perform(get("/api/transaction/getTransactionsByTypeAndAccountId/" + account.getId())
                        .param("transactionType", "WITHDRAWAL")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].transactionType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.content[0].accountId").value(account.getId()));
    }

    private Transaction saveTransaction(TransactionType type, String amount, String description)
    {
        Transaction transaction = new Transaction();
        transaction.setTransactionReference("TXN-TEST-" + type);
        transaction.setAmount(new BigDecimal(amount));
        transaction.setTransactionType(type);
        transaction.setDescription(description);
        transaction.setAccount(account);
        return transactionRepo.saveAndFlush(transaction);
    }
}
