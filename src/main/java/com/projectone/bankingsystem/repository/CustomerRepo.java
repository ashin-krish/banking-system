package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepo extends JpaRepository<Customer,Long>
{

}
