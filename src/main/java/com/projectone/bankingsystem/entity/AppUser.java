package com.projectone.bankingsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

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
    @Column(nullable = false,unique = true)
   private String userName;

    @NotBlank
    @Size(min = 8)
    @Column(nullable = false)
   private String password;

    @OneToOne(mappedBy = "appUserField")
    private Customer customer;

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    @ManyToMany()
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private   Set<Role> roles = new HashSet<>();


    public @NotBlank @Size(min = 4, max = 30) String getUserName() {
        return userName;
    }

    public void setUserName(@NotBlank @Size(min = 4, max = 30) String userName) {
        this.userName = userName;
    }

    public @NotBlank @Size(min = 8) String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank @Size(min = 8) String password) {
        this.password = password;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public void addRole(Role role)
    {
        roles.add(role);
        role.getAppUsers().add(this);

    }

    public void removeRole(Role role)
    {
        roles.remove(role);
        role.getAppUsers().remove(this);
    }

}
