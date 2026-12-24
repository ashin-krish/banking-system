package com.projectone.bankingsystem.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Customer
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Customer() {

    }

    public Long getId() {
        return id;
    }
    @NotBlank
    @Size(min = 5,max = 20)
    private String firstName;

    @NotBlank
    @Size(min = 5,max = 20)
    private String lastName;

    @NotBlank
    @Email
    private String email;


    @NotNull
    @Past
    private LocalDate dob;

    private LocalDateTime createdAt;

    private boolean isActive = true;

    @OneToOne(mappedBy = "customer",cascade = {CascadeType.PERSIST,CascadeType.MERGE},orphanRemoval = true)
    private CustomerProfile customerProfile;

    @OneToMany(mappedBy = "customer",cascade = CascadeType.PERSIST)
    private List<BankAccount> bankAccounts = new ArrayList<>();

    @OneToOne
    @JoinColumn(name = "app_user_id",nullable = false,unique = true)
    private AppUser appUserField;

    public AppUser getAppUserField() {
        return appUserField;
    }

    public void setAppUserField(AppUser appUser) {
        this.appUserField = appUser;
    }

    public @NotBlank @Size(min = 5, max = 20) String getFirstName() {
        return firstName;
    }

    public void setFirstName(@NotBlank @Size(min = 5, max = 20) String firstName) {
        this.firstName = firstName;
    }

    public @NotBlank @Size(min = 5, max = 20) String getLastName() {
        return lastName;
    }

    public void setLastName(@NotBlank @Size(min = 5, max = 20) String lastName) {
        this.lastName = lastName;
    }

    public @NotBlank @Email String getEmail() {
        return email;
    }

    public void setEmail(@NotBlank @Email String email) {
        this.email = email;
    }

    public @NotBlank @Past LocalDate getDob() {
        return dob;
    }

    public void setDob(@NotNull @Past LocalDate dob) {
        this.dob = dob;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @PrePersist
    public void setCreatedAt()
    {
       createdAt = LocalDateTime.now();
    }

    public CustomerProfile getCustomerProfile() {
        return customerProfile;
    }

    public void setCustomerProfile(CustomerProfile customerProfile) {
        this.customerProfile = customerProfile;
    }

    public void addCustomerProfile(CustomerProfile customerProfileAdd)
    {
        setCustomerProfile(customerProfileAdd);
        customerProfileAdd.setCustomer(this);
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void addBankAccount(BankAccount bankAccount)
    {
        bankAccounts.add(bankAccount);
        bankAccount.setCustomer(this);
    }

    public void addAppUser(AppUser appUser)
    {
        setAppUserField(appUser);
        appUser.setCustomer(this);

    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer(String firstName, String lastName, String email, LocalDate dob) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.dob = dob;
    }

}
