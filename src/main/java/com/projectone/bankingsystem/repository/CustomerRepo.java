package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CustomerRepo extends JpaRepository<Customer,Long>
{
    @Query("select distinct c from Customer c left join fetch c.bankAccounts")
    List<Customer> getCustomerWithBankAccount();

}
