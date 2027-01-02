package com.projectone.bankingsystem.security;

import com.projectone.bankingsystem.entity.AppUser;
import com.projectone.bankingsystem.entity.Role;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public class CustomerUserDetails implements UserDetails
{
    private final AppUser user;

    public CustomerUserDetails(AppUser user)
    {
        this.user = user;
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities()
    {
        Set<Role> roles = user.getRoles();

      return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .toList();
    }

    @Override
    public @Nullable String getPassword()
    {
       return user.getPassword();

    }

    @Override
    public String getUsername()
    {
     return user.getUserName();

    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }
}
