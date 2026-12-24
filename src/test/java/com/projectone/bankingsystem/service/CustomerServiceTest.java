package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.repository.CustomerRepo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest
{
    @Mock
    CustomerRepo customerRepo;

    @InjectMocks
    CustomerService customerService;

}
