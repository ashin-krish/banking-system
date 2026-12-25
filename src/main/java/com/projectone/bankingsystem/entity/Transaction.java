package com.projectone.bankingsystem.entity;

import com.projectone.bankingsystem.enums.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @NotBlank
     @Column(nullable = false,unique = true)
   private String transactionReference;

    @NotNull
     @Column(nullable = false,precision = 17,scale = 2)
      @DecimalMin(value = "0.01",message = " Amount must be greater than zero ")
   private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
   private TransactionType transactionType;


    @NotBlank
    @Size(max = 255)
    private String description;

    @Column(nullable = false)
   private LocalDateTime createdAt;

    private String transferReference;

    @ManyToOne
    @JoinColumn(name = "bank_account_id",nullable = false)
    private BankAccount account;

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

    public void setId(Long id) {
        this.id = id;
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

    public String getTransferReference() {
        return transferReference;
    }

    public void setTransferReference(String transferReference) {
        this.transferReference = transferReference;
    }
}
