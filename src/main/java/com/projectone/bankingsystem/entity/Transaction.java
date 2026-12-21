package com.projectone.bankingsystem.entity;

import com.projectone.bankingsystem.enums.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Transaction
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    public Long getId()
    {
        return id;
    }

    @NotNull
     @Column(nullable = false,unique = true)
    String transactionReference;

    @NotNull
     @Column(nullable = false,precision = 17,scale = 2)
    BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    TransactionType transactionType;


    @NotBlank
    String description;

    @NotNull
    LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "bank_Account_ID")
    BankAccount account;

    public @NotNull String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(@NotNull String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public @NotNull BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(@NotNull BigDecimal amount) {
        this.amount = amount;
    }

    public @NotNull TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(@NotNull TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public @NotBlank String getDescription() {
        return description;
    }

    public void setDescription(@NotBlank String description) {
        this.description = description;
    }

    public @NotNull LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @PrePersist
    public void setCreatedAt() {
         createdAt = LocalDateTime.now();
    }

    public BankAccount getAccount() {
        return account;
    }

    public void setAccount(BankAccount account) {
        this.account = account;
    }
}
