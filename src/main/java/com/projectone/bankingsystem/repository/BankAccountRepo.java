package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankAccountRepo extends JpaRepository<BankAccount,Long>
{
    List<BankAccount> getBankAccountByCustomerId(Long customerId);
}
