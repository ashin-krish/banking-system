package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.CreateBankAccountDto;
import com.projectone.bankingsystem.enums.AccountType;
import com.projectone.bankingsystem.service.BankAccountService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest
public class BankAccountControllerTest
{

    @MockitoBean
    BankAccountService bankAccountService;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;


    @Test
    void addBankAccount_WhenSuccess_Returns_IsCreated()
    {
        CreateBankAccountDto createBankAccountDto = new CreateBankAccountDto();
        createBankAccountDto.setAccountNumber("123456778909");
        createBankAccountDto.setAccountType(AccountType.SAVINGS);

        when(bankAccountService.addBankAccount(1L,any(CreateBankAccountDto.class)))

    }

}
