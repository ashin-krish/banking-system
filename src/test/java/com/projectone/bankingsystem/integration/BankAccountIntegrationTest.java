package com.projectone.bankingsystem.integration;

import com.projectone.bankingsystem.dto.CreateBankAccountDto;
import com.projectone.bankingsystem.dto.DepositRequestDto;
import com.projectone.bankingsystem.dto.TransferDtoRequest;
import com.projectone.bankingsystem.dto.WithdrawalRequestDto;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.enums.AccountType;
import com.projectone.bankingsystem.repository.BankAccountRepo;
import com.projectone.bankingsystem.repository.CustomerRepo;
import com.projectone.bankingsystem.repository.TransactionRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItems;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BankAccountIntegrationTest
{
    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    CustomerRepo customerRepo;

    @Autowired
    BankAccountRepo bankAccountRepo;

    @Autowired
    TransactionRepo transactionRepo;

    private Customer customer;
    private BankAccount account;
    private BankAccount recipient;

    @BeforeEach
    void setUp()
    {
        transactionRepo.deleteAll();
        bankAccountRepo.deleteAll();
        customerRepo.deleteAll();

        customer = customerRepo.saveAndFlush(new Customer(
                "Ashin",
                "Krish",
                "ashin.bank.account.integration@example.com",
                LocalDate.of(2000, 4, 12)
        ));

        account = new BankAccount(AccountType.SAVINGS, "123456789012");
        account.setBalance(new BigDecimal("200.00"));
        customer.addBankAccount(account);
        account = bankAccountRepo.saveAndFlush(account);

        recipient = new BankAccount(AccountType.CHECKING, "987654321098");
        customer.addBankAccount(recipient);
        recipient = bankAccountRepo.saveAndFlush(recipient);
    }

    @Test
    void addBankAccount_WhenSuccessful_CreatesAndReturnsAccount() throws Exception
    {
        CreateBankAccountDto request = new CreateBankAccountDto();
        request.setAccountNumber("111122223333");
        request.setAccountType(AccountType.SAVINGS);

        mockMvc.perform(post("/api/bankAccount/addAccount/id/" + customer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("111122223333"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.balance").value(0));

        assertEquals(3, bankAccountRepo.count());
    }

    @Test
    void getBankAccountById_WhenSuccessful_ReturnsPersistedAccount() throws Exception
    {
        mockMvc.perform(get("/api/bankAccount/getAccountById/" + account.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account.getId()))
                .andExpect(jsonPath("$.accountNumber").value("123456789012"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.balance").value(200.00));
    }

    @Test
    void getBankAccountsByCustomerId_WhenSuccessful_ReturnsCustomerAccounts() throws Exception
    {
        mockMvc.perform(get("/api/bankAccount/getAllAccountwithCustomerId/id/" + customer.getId())
                        .param("page", "0")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].accountNumber",
                        hasItems("123456789012", "987654321098")));
    }

    @Test
    void depositMoney_WhenSuccessful_UpdatesBalanceAndReturnsAccount() throws Exception
    {
        DepositRequestDto request = new DepositRequestDto(account.getId(), new BigDecimal("25.50"));

        mockMvc.perform(post("/api/bankAccount/depositMoney")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account.getId()))
                .andExpect(jsonPath("$.balance").value(225.50));

        assertEquals(new BigDecimal("225.50"),
                bankAccountRepo.findById(account.getId()).orElseThrow().getBalance());
        assertEquals(1, transactionRepo.count());
    }

    @Test
    void withdrawMoney_WhenSuccessful_UpdatesBalanceAndReturnsAccount() throws Exception
    {
        WithdrawalRequestDto request = new WithdrawalRequestDto(account.getId(), new BigDecimal("34.50"));

        mockMvc.perform(post("/api/bankAccount/withDrawMoney")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account.getId()))
                .andExpect(jsonPath("$.balance").value(165.50));

        assertEquals(new BigDecimal("165.50"),
                bankAccountRepo.findById(account.getId()).orElseThrow().getBalance());
        assertEquals(1, transactionRepo.count());
    }

    @Test
    void transferMoney_WhenSuccessful_UpdatesBothBalancesAndReturnsTransfer() throws Exception
    {
        TransferDtoRequest request = new TransferDtoRequest(
                account.getId(),
                recipient.getId(),
                new BigDecimal("25.50")
        );

        mockMvc.perform(post("/api/bankAccount/transferMoney")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromAccountId").value(account.getId()))
                .andExpect(jsonPath("$.toAccountId").value(recipient.getId()))
                .andExpect(jsonPath("$.amount").value(25.50))
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        assertEquals(new BigDecimal("174.50"),
                bankAccountRepo.findById(account.getId()).orElseThrow().getBalance());
        assertEquals(new BigDecimal("25.50"),
                bankAccountRepo.findById(recipient.getId()).orElseThrow().getBalance());
        assertEquals(2, transactionRepo.count());
    }
}
