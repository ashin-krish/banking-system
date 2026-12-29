package com.projectone.bankingsystem.integration;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CustomerIntegrationTest
{
    @Autowired
    MockMvc mockMvc;

    @Autowired
    CustomerRepo customerRepo;

    @Autowired
    ObjectMapper objectMapper;


    @Test
    void addCustomer_WhenSuccess_Returns_IsCreated() throws Exception
    {
        CreateCustomerDto createCustomerDto = new CreateCustomerDto();
        createCustomerDto.setEmail("Ash@gmail.com");
        createCustomerDto.setFirstName("Ashin");
        createCustomerDto.setLastName("krish");
        createCustomerDto.setDob(LocalDate.of(2006,4,12));

        String json = objectMapper.writeValueAsString(createCustomerDto);


    mockMvc.perform(post("/api/customer/addCustomer")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("Ash@gmail.com"));;

        Customer customer = customerRepo.findByEmail("Ash@gmail.com");

        assertEquals(1, customerRepo.count());
        assertNotNull(customer);
        assertEquals("Ash@gmail.com",customer.getEmail());
        assertEquals("Ashin",customer.getFirstName());
        assertEquals("krish",customer.getLastName());



    }

    @Test
    void getCustomerById_When_Success_Return_IsOk() throws Exception
    {
        CreateCustomerDto createCustomerDto = new CreateCustomerDto();
        createCustomerDto.setEmail("Ash@gmail.com");
        createCustomerDto.setFirstName("Ashin");
        createCustomerDto.setLastName("krish");
        createCustomerDto.setDob(LocalDate.of(2006,4,12));

        String json = objectMapper.writeValueAsString(createCustomerDto);


        mockMvc.perform(post("/api/customer/addCustomer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("Ash@gmail.com"));

        mockMvc.perform(get("/api/customer/getById/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        Optional<Customer> customer = customerRepo.findById(1L);

        assertEquals(1,customer.get().getId());
        assertEquals("Ash@gmail.com",customer.get().getEmail());

    }

    @Test
    void getAll_WhenSuccess_Returns_IsOk()
    {
        CreateCustomerDto customer1 = new CreateCustomerDto();
        customer1.setEmail("ash@gmail.com");
        customer1.setFirstName("Ashin");
        customer1.setLastName("Krish");
        customer1.setDob(LocalDate.of(2006, 4, 12));

        CreateCustomerDto customer2 = new CreateCustomerDto();
        customer2.setEmail("arun@gmail.com");
        customer2.setFirstName("ArunS");
        customer2.setLastName("Kumar");
        customer2.setDob(LocalDate.of(2005, 8, 15));

        CreateCustomerDto customer3 = new CreateCustomerDto();
        customer3.setEmail("rahul@gmail.com");
        customer3.setFirstName("Rahul");
        customer3.setLastName("Menon");
        customer3.setDob(LocalDate.of(2004, 11, 20));

    }



}
