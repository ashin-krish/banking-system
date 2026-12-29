package com.projectone.bankingsystem.integration;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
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
    void getAll_WhenSuccess_Returns_IsOk() throws Exception
    {
        Customer customer1 = new Customer(
                "Ashin",
                "Krish",
                "ashin@gmail.com",
                LocalDate.of(2006, 4, 12)
        );

        Customer customer2 = new Customer(
                "ArunS",
                "Kumar",
                "arun@gmail.com",
                LocalDate.of(2005, 8, 15)
        );

        Customer customer3 = new Customer(
                "Rahul",
                "Menon",
                "rahul@gmail.com",
                LocalDate.of(2004, 11, 20)
        );

        customerRepo.saveAll(List.of(customer1, customer2, customer3));

        mockMvc.perform(get("/api/customer/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].firstName").value("Ashin"));

        MvcResult result = mockMvc.perform(get("/api/customer/getAll"))
                .andReturn();

        Pageable pageable = PageRequest.of(0,5);

        Page<Customer> customerPage = customerRepo.findAll(pageable);

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());

        assertEquals(3,response.get("content").size());
        assertEquals("ashin@gmail.com",response.get("content").get(0).get("email")
                .asString());


    }



}
