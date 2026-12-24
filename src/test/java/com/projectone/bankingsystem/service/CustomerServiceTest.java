package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.EmailAlreadyExistsException;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest
{
    @Mock
    CustomerRepo customerRepo;

    @InjectMocks
    CustomerService customerService;

    @Test
    void customerAdd_IfSuccess_Return_CustomerResponseDto()
    {
        CreateCustomerDto dto = new CreateCustomerDto();
        dto.setEmail("ak@gmail.com");
        dto.setFirstName("Ak");

        Customer customer = new Customer();
        customer.setEmail("ak@gmail.com");
        customer.setFirstName("Ak");

        when(customerRepo.existsByEmail("ak@gmail.com")).thenReturn(false);

        when(customerRepo.save(any(Customer.class))).thenReturn(customer);

        CustomerResponseDto responseDto = customerService.addCustomer(dto);

        assertEquals("ak@gmail.com",responseDto.getEmail());
        assertEquals("Ak",responseDto.getFirstName());
        verify(customerRepo).save(any(Customer.class));
        verify(customerRepo).existsByEmail("ak@gmail.com");



    }

    @ParameterizedTest
    @ValueSource(strings = {"as@gmail.com",
                            "ab@gmail.com",
                            "df@gmail.com"})
    void addCustomer_WhenSameEmailExistsForAddCustomer_ThrowsEmailAlreadyExist(String email)
    {
        CreateCustomerDto dto = new CreateCustomerDto();
        dto.setEmail(email);

        when(customerRepo.existsByEmail(email)).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,() ->
               customerService.addCustomer(dto));
        verify(customerRepo, never()).save(any(Customer.class));


    }

    @Test
    void getCustomerById_IfSuccess_Return_CustomerResponseDto()
    {
     Customer customer = new Customer();
     customer.setId(1L);
     customer.setFirstName("Ak");

     when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

     CustomerResponseDto dto = customerService.findCustomerById(1L);

     assertEquals(1L,dto.getId());
     assertEquals("Ak",dto.getFirstName());



    }

    @Test
    void getCustomerById_whenCustomerDoesNotExist_ThrowCustomerNotFoundException()
    {
        when(customerRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,() ->
                customerService.findCustomerById(1L));
    }



}
