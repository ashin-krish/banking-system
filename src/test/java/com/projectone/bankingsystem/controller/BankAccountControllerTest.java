package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.*;
import com.projectone.bankingsystem.enums.AccountType;
import com.projectone.bankingsystem.exception.BankAccountNotFoundException;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.InactiveCustomerException;
import com.projectone.bankingsystem.exception.InsufficientBalanceException;
import com.projectone.bankingsystem.exception.InvalidTransactionAmountException;
import com.projectone.bankingsystem.service.BankAccountService;

import com.projectone.bankingsystem.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BankAccountController.class)
public class BankAccountControllerTest
{

    @MockitoBean
    BankAccountService bankAccountService;

    @MockitoBean
    CustomerService customerService;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;


    @Test
    void addBankAccount_WhenSuccess_Returns_IsCreated() throws Exception
    {
        CreateBankAccountDto createBankAccountDto = new CreateBankAccountDto();
        createBankAccountDto.setAccountNumber("123456778909");
        createBankAccountDto.setAccountType(AccountType.SAVINGS);
        BankAccountResponseDto responseDto = new BankAccountResponseDto();
        responseDto.setAccountNumber("123456778909");
        responseDto.setAccountType(AccountType.SAVINGS);


        when(bankAccountService.addBankAccount(eq(1L),any(CreateBankAccountDto.class))).
thenReturn(responseDto);

        String json = objectMapper.writeValueAsString(createBankAccountDto);

        mockMvc.perform(post("/api/bankAccount/addAccount/id/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("123456778909"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"));

    }

    @Test
    void addBankAccount_WhenCustomerDoesNotExist_Return_NotFound() throws Exception
    {
        CreateBankAccountDto createBankAccountDto = new CreateBankAccountDto();
        createBankAccountDto.setAccountNumber("123456778909");
        createBankAccountDto.setAccountType(AccountType.SAVINGS);

        String json = objectMapper.writeValueAsString(createBankAccountDto);

        when(bankAccountService.addBankAccount(eq(1L),any(CreateBankAccountDto.class)))
                .thenThrow(CustomerNotFoundException.class);


            mockMvc.perform(post("/api/bankAccount/addAccount/id/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isNotFound());

    }

    @Test
    void addBankAccount_whenCustomerIsNotActive_Return_Forbidden() throws Exception
    {
        CreateBankAccountDto createBankAccountDto = new CreateBankAccountDto();
        createBankAccountDto.setAccountNumber("123456778909");
        createBankAccountDto.setAccountType(AccountType.SAVINGS);
        String json = objectMapper.writeValueAsString(createBankAccountDto);

        when(bankAccountService.addBankAccount(eq(1L),any(CreateBankAccountDto.class)))
                .thenThrow(InactiveCustomerException.class);

        mockMvc.perform(post("/api/bankAccount/addAccount/id/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isForbidden());


    }

    @Test
    void getAccountById_WhenSuccess_Returns_IsOk() throws Exception
    {
        BankAccountResponseDto responseDto = new BankAccountResponseDto();
        responseDto.setAccountType(AccountType.SAVINGS);

        when(bankAccountService.getBankAccountById(1L)).thenReturn(responseDto);

        mockMvc.perform(get("/api/bankAccount/getAccountById/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountType").value("SAVINGS"));
    }

    @Test
    void getAccountById_WhenAccountDoesNotExists_Returns_NotFound() throws Exception
    {
        when(bankAccountService.getBankAccountById(1L)).thenThrow(BankAccountNotFoundException.class);

        mockMvc.perform(get("/api/bankAccount/getAccountById/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllAccounts_WhenCustomerExists_ReturnsAccountPage() throws Exception
    {
        BankAccountResponseDto account = new BankAccountResponseDto();
        account.setAccountNumber("123456789101");
        account.setAccountType(AccountType.SAVINGS);

        Pageable pageable = PageRequest.of(0, 10);
        Page<BankAccountResponseDto> page = new PageImpl<>(List.of(account), pageable, 1);

        when(bankAccountService.getAccountsByCustomerId(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/bankAccount/getAllAccountwithCustomerId/id/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].accountNumber").value("123456789101"))
                .andExpect(jsonPath("$.content[0].accountType").value("SAVINGS"));
    }

    @Test
    void getAllAccounts_WhenCustomerDoesNotExist_ReturnsNotFound() throws Exception
    {
        when(bankAccountService.getAccountsByCustomerId(eq(1L), any(Pageable.class)))
                .thenThrow(CustomerNotFoundException.class);

        mockMvc.perform(get("/api/bankAccount/getAllAccountwithCustomerId/id/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void depositMoney_WhenSuccess_Returns_IsOk() throws Exception
    {
        DepositRequestDto depositRequestDto = new DepositRequestDto();
        depositRequestDto.setAccountId(1L);
        depositRequestDto.setAmount(new BigDecimal("1000"));
        BankAccountResponseDto responseDto = new BankAccountResponseDto();
        responseDto.setAccountNumber("123456789101");

        String json = objectMapper.writeValueAsString(depositRequestDto);

        when(bankAccountService.deposit(any(DepositRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/bankAccount/depositMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("123456789101"));

        verify(bankAccountService, times(1))
                .deposit(any(DepositRequestDto.class));

    }

    @Test
    void depositMoney_WhenAmountISLessThatThanZero_Returns_BadRequest() throws Exception
    {
        DepositRequestDto depositRequestDto = new DepositRequestDto();
        depositRequestDto.setAccountId(1L);
        String json = objectMapper.writeValueAsString(depositRequestDto);

        when(bankAccountService.deposit(any(DepositRequestDto.class))).thenThrow(InvalidTransactionAmountException.class);

        mockMvc.perform(post("/api/bankAccount/depositMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

    }

    @Test
    void depositMoney_WhenAccountDoesNotExist_ReturnsNotFound() throws Exception
    {
        DepositRequestDto depositRequestDto = new DepositRequestDto();
        depositRequestDto.setAccountId(1L);
        depositRequestDto.setAmount(new BigDecimal("1000"));
        String json = objectMapper.writeValueAsString(depositRequestDto);

        when(bankAccountService.deposit(any(DepositRequestDto.class)))
                .thenThrow(BankAccountNotFoundException.class);

        mockMvc.perform(post("/api/bankAccount/depositMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void withDrawMoney_WhenSuccess_Return_s_IsOk() throws Exception
    {

        WithdrawalRequestDto withdrawalRequestDto = new WithdrawalRequestDto();
        withdrawalRequestDto.setAccountId(1L);
        withdrawalRequestDto.setAmount(new BigDecimal("1000"));
        BankAccountResponseDto bankAccountResponseDto = new BankAccountResponseDto();
        bankAccountResponseDto.setAccountNumber("123456789102");
        String json = objectMapper.writeValueAsString(withdrawalRequestDto);

        when(bankAccountService.withdraw(any(WithdrawalRequestDto.class))).thenReturn(bankAccountResponseDto);

        mockMvc.perform(post("/api/bankAccount/withDrawMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("123456789102"));


    }

    @Test
    void withdrawMoney_WhenAmountIsInvalid_ReturnsBadRequest() throws Exception
    {
        WithdrawalRequestDto withdrawalRequestDto = new WithdrawalRequestDto();
        withdrawalRequestDto.setAccountId(1L);
        withdrawalRequestDto.setAmount(BigDecimal.ZERO);
        String json = objectMapper.writeValueAsString(withdrawalRequestDto);

        mockMvc.perform(post("/api/bankAccount/withDrawMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(bankAccountService, never()).withdraw(any(WithdrawalRequestDto.class));
    }

    @Test
    void withdrawMoney_WhenAccountDoesNotExist_ReturnsNotFound() throws Exception
    {
        WithdrawalRequestDto withdrawalRequestDto = new WithdrawalRequestDto();
        withdrawalRequestDto.setAccountId(1L);
        withdrawalRequestDto.setAmount(new BigDecimal("100"));
        String json = objectMapper.writeValueAsString(withdrawalRequestDto);

        when(bankAccountService.withdraw(any(WithdrawalRequestDto.class)))
                .thenThrow(BankAccountNotFoundException.class);

        mockMvc.perform(post("/api/bankAccount/withDrawMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void withdrawMoney_WhenBalanceIsInsufficient_ReturnsConflict() throws Exception
    {
        WithdrawalRequestDto withdrawalRequestDto = new WithdrawalRequestDto();
        withdrawalRequestDto.setAccountId(1L);
        withdrawalRequestDto.setAmount(new BigDecimal("100"));
        String json = objectMapper.writeValueAsString(withdrawalRequestDto);

        when(bankAccountService.withdraw(any(WithdrawalRequestDto.class)))
                .thenThrow(InsufficientBalanceException.class);

        mockMvc.perform(post("/api/bankAccount/withDrawMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void transferMoney_whenSuccess_Return_isOk() throws Exception
    {
        TransferDtoRequest transferDtoRequest = new TransferDtoRequest();
        transferDtoRequest.setFromAccountId(1L);
        transferDtoRequest.setToAccountId(2L);
        transferDtoRequest.setAmount(new BigDecimal("1000"));

        TransferResponseDto responseDto = new TransferResponseDto();

        responseDto.setAmount(new BigDecimal("1000"));
        responseDto.setFromAccountId(1L);
        responseDto.setToAccountId(2L);

        String json = objectMapper.writeValueAsString(transferDtoRequest);

        when(bankAccountService.transferMoney(any(TransferDtoRequest.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/bankAccount/transferMoney")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value("1000"));


    }

}

