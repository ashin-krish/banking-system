package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepo extends JpaRepository<Transaction,Long>
{
    @Query("select t from Transaction t join t.account a where a.id = :accountId")
    List<Transaction> findTransactionsByAccountId(@Param("accountId") Long accountId);

    @Query("""
        select t from Transaction t 
        join t.account a 
        join a.customer c 
        where c.id = :customerId
""")
    List<Transaction> getTransactionByCustomerId(@Param("customerId") Long customerId);

    @Query(" select distinct t from Transaction t left join fetch t.account ")
    List<Transaction> getTransactionWithBankAccount();

    @EntityGraph(attributePaths = {"account"})
    Optional<Transaction> findWithAccountById(Long id);

    Page<Transaction> getTransactionByTransactionType(TransactionType transactionType, Pageable pageable);

    Page<Transaction> getTransactionByTransactionTypeAndAccountId(
            TransactionType transactionType,
            Long accountId,
            Pageable pageable);

    Transaction getTransactionByTransactionReference(String transactionReference);

}
