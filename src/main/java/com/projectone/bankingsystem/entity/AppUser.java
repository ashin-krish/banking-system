package com.projectone.bankingsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.mapping.Set;

import java.util.ArrayList;
import java.util.HashSet;

@Entity
public class AppUser {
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
     @Size(min = 4,max = 30)
    String userName;

    @NotBlank
            @Size(min = 8)
    String password;


    @ManyToMany()
    Set<Role> roles = new HashSet<>();






}
