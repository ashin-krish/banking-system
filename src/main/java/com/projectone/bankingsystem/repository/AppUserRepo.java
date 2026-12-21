package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepo extends JpaRepository<AppUser,Long> 
{
    AppUser findByUserName(String userName);
}
