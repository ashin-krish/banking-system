package com.projectone.bankingsystem.integration;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerUpdateDto;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    @BeforeEach
    void clearCustomers()
    {
        customerRepo.deleteAll();
    }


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
                .andExpect(jsonPath("$.email").value("Ash@gmail.com"));

        Customer customer = customerRepo.findByEmail("Ash@gmail.com");

        assertEquals(1, customerRepo.count());
        assertNotNull(customer);
        assertEquals("Ash@gmail.com", customer.getEmail());
        assertEquals("Ashin", customer.getFirstName());
        assertEquals("krish", customer.getLastName());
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

        Customer savedCustomer = customerRepo.findByEmail("Ash@gmail.com");

        mockMvc.perform(get("/api/customer/getById/" + savedCustomer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedCustomer.getId()));

        Customer customer = customerRepo.findById(savedCustomer.getId()).orElseThrow();
        assertEquals(savedCustomer.getId(), customer.getId());
        assertEquals("Ash@gmail.com", customer.getEmail());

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

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());

        assertEquals(3, response.get("content").size());
        assertEquals("ashin@gmail.com", response.get("content").get(0).get("email").asString());
    }

    @Test
    void updateCustomer_WhenSuccessful_UpdatesAndReturnsCustomer() throws Exception
    {
        Customer savedCustomer = customerRepo.save(new Customer(
                "Ashin",
                "Krish",
                "ashin@gmail.com",
                LocalDate.of(2006, 4, 12)
        ));

        CustomerUpdateDto updateDto = new CustomerUpdateDto(
                "AshinUpdated",
                "KrishUpdated",
                "ashin.updated@gmail.com"
        );

        mockMvc.perform(put("/api/customer/updateCustomer/id/" + savedCustomer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedCustomer.getId()))
                .andExpect(jsonPath("$.firstName").value("AshinUpdated"))
                .andExpect(jsonPath("$.lastName").value("KrishUpdated"))
                .andExpect(jsonPath("$.email").value("ashin.updated@gmail.com"));

        Customer updatedCustomer = customerRepo.findById(savedCustomer.getId()).orElseThrow();
        assertEquals("AshinUpdated", updatedCustomer.getFirstName());
        assertEquals("KrishUpdated", updatedCustomer.getLastName());
        assertEquals("ashin.updated@gmail.com", updatedCustomer.getEmail());
    }

    @Test
    void updateCustomer_WhenCustomerDoesNotExist_ReturnsNotFound() throws Exception
    {
        CustomerUpdateDto updateDto = new CustomerUpdateDto(
                "AshinUpdated",
                "KrishUpdated",
                "ashin.updated@gmail.com"
        );

        mockMvc.perform(put("/api/customer/updateCustomer/id/0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deactivateCustomer_WhenSuccessful_DeactivatesAndReturnsNoContent() throws Exception
    {
        Customer savedCustomer = customerRepo.save(new Customer(
                "Ashin",
                "Krish",
                "ashin@gmail.com",
                LocalDate.of(2006, 4, 12)
        ));

        mockMvc.perform(delete("/api/customer/deactivate/id/" + savedCustomer.getId()))
                .andExpect(status().isNoContent());

        Customer deactivatedCustomer = customerRepo.findById(savedCustomer.getId()).orElseThrow();
        assertFalse(deactivatedCustomer.isActive());
    }

    @Test
    void deactivateCustomer_WhenCustomerDoesNotExist_ReturnsNotFound() throws Exception
    {
        mockMvc.perform(delete("/api/customer/deactivate/id/0"))
                .andExpect(status().isNotFound());
    }
}
