package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.dto.CustomerUpdateDto;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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

    @Test
    void getAllCustomers_IfSuccess_ReturnCustomerResponseDto()
    {
        Customer customer1 = new Customer();
        customer1.setId(3L);
        Customer customer2 = new Customer();
        customer2.setId(2L);
        Customer customer = new Customer();
        customer.setId(1L);


        when(customerRepo.findAll()).thenReturn(List.of(customer,customer1,customer2));

        List<CustomerResponseDto> dtos = customerService.getAllCustomers();

        assertEquals(3,dtos.size());
        assertEquals(1L,dtos.getFirst().getId());
        assertEquals(3L, dtos.get(1).getId());
        assertEquals(2L, dtos.get(2).getId());

    }

    @Test
    void getAllCustomer_EmptyCustomer()
    {
        when(customerRepo.findAll()).thenReturn(List.of());

        List<CustomerResponseDto> dtos = customerService.getAllCustomers();

        assertTrue(dtos.isEmpty());

    }

    @Test
    void updateCustomer_IfSuccess_Return_CustomerResponseDto()
    {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("Ak");
        customer.setLastName("Krish");
        customer.setEmail("Ak@gmail.com");

        CustomerUpdateDto updateDto = new CustomerUpdateDto();

        updateDto.setEmail("kk@gmail.com");
        updateDto.setFirstName("bk");
        updateDto.setLastName("cj");

        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        CustomerResponseDto responseDto = customerService.updateCustomer(1L,updateDto);


        assertEquals(1L, responseDto.getId());
        assertEquals(updateDto.getFirstName(),responseDto.getFirstName());
        assertEquals(updateDto.getLastName(), responseDto.getLastName());
        assertEquals(updateDto.getEmail(),responseDto.getEmail());

    }

    @Test
    void updateCustomer_WhenEmailAlreadyExist_ThrowEmailAlreadyExitException()
    {
        CustomerUpdateDto dto = new CustomerUpdateDto();
        dto.setEmail("ak@gmail.com");
        Customer customer = new Customer();
        customer.setId(1L);


        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepo.existsByEmailAndIdNot("ak@gmail.com",1L)).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,() ->
                customerService.updateCustomer(1L,dto));

    }

    @Test
    void updateCustomer_SameCustomerChangesNameWithExistingEmail_Return_CustomerResponseDto()
    {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setEmail("ak@gmail.com");
        customer.setFirstName("Ak");

        CustomerUpdateDto updateDto = new CustomerUpdateDto();
        updateDto.setLastName("Fk");
        updateDto.setFirstName("Ashin");
        updateDto.setEmail("ak@gmail.com");

        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepo.existsByEmailAndIdNot("ak@gmail.com",1L)).thenReturn(false);

        CustomerResponseDto responseDto = customerService.updateCustomer(1L,updateDto);

        assertEquals("ak@gmail.com", responseDto.getEmail());
        assertEquals("Ashin", responseDto.getFirstName());
        assertEquals("Fk", responseDto.getLastName());

    }

    @Test
    void updateCustomer_WhenCustomerDoesNotExist_ThrowCustomerNotFoundException()
    {
        CustomerUpdateDto dto = new CustomerUpdateDto();
        when(customerRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,() ->
                customerService.updateCustomer(1L,dto));

    }

    @Test
    void deactivateCustomer()
    {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setActive(true);

        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));

        customerService.deactivateCustomer(1L);

        assertFalse(customer.isActive());
    }

    @Test
    void deActivateCustomer_WhenCustomerIsNoFound_ThrowCustomerNotFoundException()
    {
        CustomerUpdateDto dto = new CustomerUpdateDto();
        when(customerRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,() ->
                customerService.deactivateCustomer(1L));

    }






}
