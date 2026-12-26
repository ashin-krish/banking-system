package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest
{
    @MockitoBean
    private CustomerService customerService;

    @Autowired
   private MockMvc mockMvc;

   @Test
   void getCustomerById_WhenCustomerExists_ReturnsCustomer() throws Exception
   {
       CustomerResponseDto responseDto = new CustomerResponseDto();
       responseDto.setFirstName("Ak");
       responseDto.setLastName("Bk");

       when(customerService.findCustomerById(1L)).thenReturn(responseDto);

       mockMvc.perform(get("/api/customer/getById/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.firstName").value("Ak"))
               .andExpect(jsonPath("$.lastName").value("Bk"));
   }


}
