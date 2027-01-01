package com.projectone.bankingsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Role {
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
    @Size(min = 8,max = 20)
    @Column(nullable = false,unique = true)
    private String name;

    @ManyToMany(mappedBy = "roles")
   private Set<AppUser> appUsers = new HashSet<>();

    public Set<AppUser> getAppUsers() {
        return appUsers;
    }

    public void setAppUsers(Set<AppUser> appUsers) {
        this.appUsers = appUsers;
    }

    public @NotBlank @Size(min = 8, max = 20) String getName() {
        return name;
    }

    public void setName(@NotBlank @Size(min = 8, max = 20) String name) {
        this.name = name;
    }
}
