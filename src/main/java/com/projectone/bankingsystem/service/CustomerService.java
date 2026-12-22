package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.entity.Customer;
import com.projectone.bankingsystem.exception.CustomerAlreadyExistsException;
import com.projectone.bankingsystem.exception.EmailAlreadyExistsException;
import com.projectone.bankingsystem.repository.CustomerRepo;
import org.springframework.stereotype.Service;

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
        boolean isEmailExists = customerRepo.existsByEmail(customer.getEmail());
        if(isEmailExists)
        {
            throw new EmailAlreadyExistsException("Email Already Exist");
        }

        boolean isCustomerExists = customerRepo.existsById(customer.getId());

        if(isCustomerExists)
        {
            throw new CustomerAlreadyExistsException(" Customer Already Exists ");
        }

        return customerRepo.save(customer);


    }

}
