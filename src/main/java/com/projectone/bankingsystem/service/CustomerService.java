package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.dto.CustomerUpdateDto;
import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.exception.EmailAlreadyExistsException;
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

    public Customer addCustomer(Customer customer)
    {
        if (customerRepo.existsByEmail(customer.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        return customerRepo.save(customer);
    }

    public Customer findCustomerById(Long id)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

        return customer;
    }

    public List<Customer> getAllCustomers()
    {
        return customerRepo.findAll();
    }

    public Customer updateCustomer(Long id, CustomerUpdateDto customerUpdateDto)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() -> new CustomerNotFoundException(" Customer Not Found "));

        customer.setFirstName(customerUpdateDto.getFirstName());
        customer.setLastName(customerUpdateDto.getLastName());

        if(customerRepo.existsByEmailAndIdNot(customerUpdateDto.getEmail(),id))
        {
            throw new EmailAlreadyExistsException(" Email Already Registered ");
        }

        customer.setEmail(customerUpdateDto.getEmail());

        return customerRepo.save(customer);
    }

    @Transactional
    public void deactivateCustomer(Long id)
    {
        Customer customer = customerRepo.findById(id).orElseThrow(() -> new CustomerNotFoundException("Customer Not Found "));

        customer.setActive(false);

    }

}
