package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.BankAccountResponseDto;
import com.projectone.bankingsystem.dto.CreateBankAccountDto;
import com.projectone.bankingsystem.enums.AccountType;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.InactiveCustomerException;
import com.projectone.bankingsystem.service.BankAccountService;

import com.projectone.bankingsystem.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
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
}
