package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CustomerRepo extends JpaRepository<Customer,Long>
{
    @Query("select distinct c from Customer c left join fetch c.bankAccounts")
    List<Customer> getCustomerWithBankAccount();

    /*@EntityGraph(attributePaths = {"bankAccounts" ,
            "bankAccounts.transactions"})
    Optional<Customer> getCustomerAndTransactionWithId(Long id);
*/
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);


}
