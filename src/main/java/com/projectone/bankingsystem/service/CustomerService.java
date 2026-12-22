package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.exception.EmailAlreadyExistsException;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.springframework.stereotype.Service;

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

}
