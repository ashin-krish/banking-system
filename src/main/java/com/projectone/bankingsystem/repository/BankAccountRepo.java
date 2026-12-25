package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.BankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepo extends JpaRepository<BankAccount,Long>
{
    Page<BankAccount> getBankAccountByCustomerId(Long customerId, Pageable pageable);

    @Query("""
     select b from BankAccount b 
    join b.customer c where 
   c.firstName = :firstName
     and c.lastName = :lastName
  """ )
    List<BankAccount> getBankAccountByName(@Param("firstName") String firstName,

                                           @Param("lastName") String lastName);

    @Query(" select b from BankAccount b join fetch b.customer c where c.id = :customerId")
    List<BankAccount> getBankAccountWithCustomerId(@Param("customerId") Long customerId);

    @Query("select distinct b from BankAccount b left join fetch b.transactions ")
    List<BankAccount> getBankAccountWithTransactionId();


    @EntityGraph(attributePaths = {"customer"})
    Optional<BankAccount> findWithCustomerById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BankAccount b where b.id = :accountId")
    Optional<BankAccount> getBankAccountWithLock(@Param("accountId") Long id);

}
