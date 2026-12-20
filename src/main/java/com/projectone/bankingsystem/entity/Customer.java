package com.projectone.bankingsystem.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Customer
{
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
    @Size(min = 5,max = 20)
    private String firstName;

    @NotBlank
    @Size(min = 5,max = 20)
    private String LastName;

    @NotBlank
    @Email
    private String email;


    @NotBlank
    @Past
    private LocalDate dob;

    private LocalDateTime createdAt;

    @OneToOne()
    @JoinColumn(name = "customer_id")
    private CustomerProfile customerProfile;


    public @NotBlank @Size(min = 5, max = 20) String getFirstName() {
        return firstName;
    }

    public void setFirstName(@NotBlank @Size(min = 5, max = 20) String firstName) {
        this.firstName = firstName;
    }

    public @NotBlank @Size(min = 5, max = 20) String getLastName() {
        return LastName;
    }

    public void setLastName(@NotBlank @Size(min = 5, max = 20) String lastName) {
        LastName = lastName;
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

    public void setDob(@NotBlank @Past LocalDate dob) {
        this.dob = dob;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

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

    }
}
