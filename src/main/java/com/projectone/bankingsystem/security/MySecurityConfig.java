package com.projectone.bankingsystem.security;

import org.springframework.context.annotation.Configuration;

@Configuration
public class MySecurityConfig
{
    private final CustomerUserDetailService customerUserDetailService;

    MySecurityConfig(CustomerUserDetailService customerUserDetailService)
    {
        this.customerUserDetailService=customerUserDetailService;
    }

}
