package com.projectone.bankingsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class CustomerProfile {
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
    @Size(max = 255)
    private String address;

    @NotBlank
    @Pattern(regexp = "^[6-9][0-9]{9}$",
    message = "Enter a valid 10 digit Indian mobile number")
    private String phoneNumber;

    @NotBlank
    private String gender;

@NotNull
@OneToOne()
@JoinColumn(name = "customer_Id",nullable = false,unique = true)
    private Customer customer;

    public @NotBlank @Size(max = 255) String getAddress() {
        return address;
    }

    public void setAddress(@NotBlank @Size(max = 255) String address) {
        this.address = address;
    }

    public @NotBlank @Pattern(regexp = "^[6-9][0-9]{9}$",
            message = "Enter a valid 10 digit Indian mobile number") String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(@NotBlank @Pattern(regexp = "^[6-9][0-9]{9}$",
            message = "Enter a valid 10 digit Indian mobile number") String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public @NotBlank String getGender() {
        return gender;
    }

    public void setGender(@NotBlank String gender) {
        this.gender = gender;
    }

    public @NotNull Customer getCustomer() {
        return customer;
    }

    public void setCustomer(@NotNull Customer customer) {
        this.customer = customer;
    }
}
