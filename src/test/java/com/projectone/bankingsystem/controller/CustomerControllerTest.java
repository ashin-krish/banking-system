package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.EmailAlreadyExistsException;
import com.projectone.bankingsystem.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest
{
    @MockitoBean
    private CustomerService customerService;

    @Autowired
   private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

   @Test
   void getCustomerById_WhenCustomerDoesNotExist_Return_NotFound() throws Exception
   {
    when(customerService.findCustomerById(1L)).thenThrow(CustomerNotFoundException.class);

    mockMvc.perform(get("/api/customer/getById/"))
            .andExpect(status().isNotFound());
   }

    @Test
    void addCustomer_IfSuccess_ReturnCustomerResponseDto() throws Exception{

        CreateCustomerDto createCustomerDto = new CreateCustomerDto();
        createCustomerDto.setEmail("Ak@gmail.com");
        createCustomerDto.setFirstName("ArunSps");
        createCustomerDto.setDob(LocalDate.of(2023, 10, 10));
        createCustomerDto.setLastName("rahulSps");

        String json = objectMapper.writeValueAsString(createCustomerDto);

        CustomerResponseDto responseDto = new CustomerResponseDto();

        responseDto.setEmail("Ak@gmail.com");
        responseDto.setFirstName("ArunSps");
        responseDto.setDob(LocalDate.of(2023, 10, 10));
        responseDto.setLastName("rahulSps");


        when(customerService.addCustomer(any(CreateCustomerDto.class))).thenReturn(responseDto);


        mockMvc.perform(post("/api/customer/addCustomer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("ArunSps"))
                .andExpect(jsonPath("$.lastName").value("rahulSps"))
                .andExpect(jsonPath("$.email").value("Ak@gmail.com"));
                 verify(customerService).addCustomer(any(CreateCustomerDto.class));

    }

    @Test
    void addCustomer_InvalidInput_Returns_BadRequest() throws Exception
    {
        CreateCustomerDto createCustomerDto = new CreateCustomerDto();
        createCustomerDto.setEmail("Agmailcom");
        createCustomerDto.setFirstName("ak");
        createCustomerDto.setDob(LocalDate.of(2023, 10, 10));
        createCustomerDto.setLastName("bn");

        String json = objectMapper.writeValueAsString(createCustomerDto);

        CustomerResponseDto customerResponseDto = new CustomerResponseDto();

        when(customerService.addCustomer(any(CreateCustomerDto.class))).thenReturn(customerResponseDto);

        mockMvc.perform(post("/api/customer/addCustomer"))
                .andExpect(status().isBadRequest());

    }

    @Test
    void addCustomer_EmailAlreadyExist_Returns_Conflict() throws Exception
    {
        CreateCustomerDto createCustomerDto = new CreateCustomerDto();
        createCustomerDto.setEmail("ask@gmail.com");
        createCustomerDto.setFirstName("ArunSPS");
        createCustomerDto.setDob(LocalDate.of(2023, 10, 10));
        createCustomerDto.setLastName("RahulSps");

        String json = objectMapper.writeValueAsString(createCustomerDto);

        CustomerResponseDto customerResponseDto = new CustomerResponseDto();

        when(customerService.addCustomer(any(CreateCustomerDto.class))).thenThrow(EmailAlreadyExistsException.class);

        mockMvc.perform(post("/api/customer/addCustomer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());


    }


}
