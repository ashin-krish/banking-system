package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.dto.CustomerUpdateDto;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.EmailAlreadyExistsException;
import com.projectone.bankingsystem.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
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

    mockMvc.perform(get("/api/customer/getById/1"))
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

        mockMvc.perform(post("/api/customer/addCustomer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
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

    @Test
    void getAllCustomer_WhenSuccess_Return_DefaultPageOfCustomer() throws Exception
    {
        CustomerResponseDto customer1 = new CustomerResponseDto();
        customer1.setFirstName("ArunSPS");
        customer1.setLastName("RahulSps");
        customer1.setEmail("arun@gmail.com");

        CustomerResponseDto customer2 = new CustomerResponseDto();
        customer2.setFirstName("JohnSPS");
        customer2.setLastName("DavidSps");
        customer2.setEmail("john@gmail.com");

        Pageable pageable = PageRequest.of(0,5);

        Page<CustomerResponseDto> page = new PageImpl<>(List.of(customer1,customer2),pageable,2);

        when(customerService.getAllCustomers(any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/customer/getAll"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.number").value(0));

    }

    @Test
    void updateCustomer_WhenCustomerDoesNotExist_Returns_NotFound() throws Exception
    {
        CustomerUpdateDto updateDto = new CustomerUpdateDto();

        String json = objectMapper.writeValueAsString(updateDto);

        when(customerService.updateCustomer(eq(1L),any(CustomerUpdateDto.class))).thenThrow(CustomerNotFoundException.class);

        mockMvc.perform(put("/api/customer/updateCustomer/id/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());

    }

    @Test
    void updateCustomer_WhenEmailAlreadyExist_Returns_Conflict() throws Exception
    {
        CustomerUpdateDto updateDto = new CustomerUpdateDto();

        String json = objectMapper.writeValueAsString(updateDto);

        when(customerService.updateCustomer(eq(1L),any(CustomerUpdateDto.class))).thenThrow(EmailAlreadyExistsException.class);

        mockMvc.perform(put("/api/customer/updateCustomer/id/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isConflict());


    }

    @Test
    void updateCustomer_WhenSuccessFull_Returns_Ok() throws Exception
    {
        CustomerUpdateDto updateDto = new CustomerUpdateDto();
        updateDto.setLastName("ashKrish");
        CustomerResponseDto responseDto = new CustomerResponseDto();
        responseDto.setEmail("ashKrish");

        String json = objectMapper.writeValueAsString(updateDto);

        when(customerService.updateCustomer(eq(1L),any(CustomerUpdateDto.class))).thenReturn(responseDto);

        mockMvc.perform(put("/api/customer/updateCustomer/id/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ashKrish"));



    }

    @Test
    void deActiveCustomer_WhenSuccessful_Returns_Ok() throws Exception
    {
       doNothing().when(customerService).deactivateCustomer(1L);
       mockMvc.perform(delete("/api/customer/deactivate/id/1"))
               .andExpect(status().isNoContent());

    }

    @Test
    void deActivateAccount_WhenNoCustomerExist_Return_NotFound() throws Exception
    {
        doThrow(CustomerNotFoundException.class).when(customerService).deactivateCustomer(1L);

        mockMvc.perform(delete("/api/customer/deactivate/id/1"))
                .andExpect(status().isNotFound());
    }

}
