package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.service.BankAccountService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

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


    }

}
