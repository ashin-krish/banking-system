package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.service.CustomerService;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest
{
    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
   private MockMvc mockMvc;


}
