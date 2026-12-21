package com.projectone.bankingsystem.entity;

import com.projectone.bankingsystem.enums.AccountType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class BankAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    @NotBlank
    @Column(unique = true,nullable = false)
    @Pattern(regexp = "^[0-9]{12}$",
    message = "Account number must contain exactly 12 digit")
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(nullable = false)
    AccountType accountType;

    @NotNull
    @Column(nullable = false,precision = 19,scale = 2)
    BigDecimal balance = BigDecimal.ZERO;

    LocalDateTime createdAt;


    @ManyToOne
    @JoinColumn(name = "customer_Id",nullable = false)
    private Customer customer;

    public @NotBlank String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(@NotBlank String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public @NotNull AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(@NotNull AccountType accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
}
