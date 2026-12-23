package com.projectone.bankingsystem.mapper;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.entity.Customer;

public class CustomerMapper
{
    public static CustomerResponseDto toDto(Customer customer)
    {
        return new CustomerResponseDto(customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getDob(),
                customer.isActive());
    }

    public static Customer toEntity(CreateCustomerDto dto)
    {
        return new Customer(dto.getFirstName(),
                dto.getLastName(),
                dto.getEmail(),
                dto.getDob());
    }

}
