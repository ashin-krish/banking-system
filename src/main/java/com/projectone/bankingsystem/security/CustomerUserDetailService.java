package com.projectone.bankingsystem.security;

import com.projectone.bankingsystem.entity.AppUser;
import com.projectone.bankingsystem.exception.CustomerNotFoundException;
import com.projectone.bankingsystem.repository.AppUserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomerUserDetailService implements UserDetailsService {

    private final AppUserRepo appUserRepo;

   public CustomerUserDetailService(AppUserRepo appUserRepo)
    {
        this.appUserRepo=appUserRepo;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        AppUser appUser = appUserRepo.findByUserName(username).orElseThrow(() -> new UsernameNotFoundException("No Customer Exist"));

        return new CustomerUserDetails(appUser);

    }
}
