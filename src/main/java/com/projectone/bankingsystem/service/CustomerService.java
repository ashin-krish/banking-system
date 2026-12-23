package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.dto.CustomerUpdateDto;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.EmailAlreadyExistsException;
import com.projectone.bankingsystem.mapper.CustomerMapper;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService
{
    CustomerRepo customerRepo;

    CustomerService(CustomerRepo customerRepo)
    {
        this.customerRepo=customerRepo;
    }

    public CustomerResponseDto addCustomer(CreateCustomerDto  dto)
    {
        Customer customer = CustomerMapper.toEntity(dto);

        if (customerRepo.existsByEmail(customer.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        Customer savedCustomer = customerRepo.save(customer);
        return CustomerMapper.toDto(savedCustomer);
    }

    public CustomerResponseDto findCustomerById(Long id)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

        return CustomerMapper.toDto(customer);
    }

    public List<CustomerResponseDto> getAllCustomers()
    {

        List<Customer> customers = customerRepo.findAll();

        return customers.stream()
                .map(CustomerMapper::toDto)
                .toList();
    }

    @Transactional
    public CustomerResponseDto updateCustomer(Long id, CustomerUpdateDto customerUpdateDto)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() -> new CustomerNotFoundException(" Customer Not Found "));

        customer.setFirstName(customerUpdateDto.getFirstName());
        customer.setLastName(customerUpdateDto.getLastName());

        if(customerRepo.existsByEmailAndIdNot(customerUpdateDto.getEmail(),id))
        {
            throw new EmailAlreadyExistsException(" Email Already Registered ");
        }

        customer.setEmail(customerUpdateDto.getEmail());

        return CustomerMapper.toDto(customer);
    }

    @Transactional
    public void deactivateCustomer(Long id)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() -> new CustomerNotFoundException("Customer Not Found "));

        customer.setActive(false);

    }

}
