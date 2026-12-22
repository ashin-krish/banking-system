package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepo extends JpaRepository<Transaction,Long>
{

}
