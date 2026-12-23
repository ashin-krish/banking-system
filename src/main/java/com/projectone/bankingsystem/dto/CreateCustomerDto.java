package com.projectone.bankingsystem.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class CreateCustomerDto
{
    @NotBlank
    @Size(min = 5, max = 20)
    private String firstName;

    @NotBlank
    @Size(min = 5, max = 20)
    private String lastName;

    @NotBlank
    @Email
    private String email;

    @NotNull
    @Past
    private LocalDate dob;

    public CreateCustomerDto() {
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

    public @NotNull @Past LocalDate getDob() {
        return dob;
    }

    public void setDob(@NotNull @Past LocalDate dob) {
        this.dob = dob;
    }

    public CreateCustomerDto(String firstName, String lastName, String email, LocalDate dob) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.dob = dob;
    }
}
