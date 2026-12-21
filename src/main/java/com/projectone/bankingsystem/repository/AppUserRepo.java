package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepo extends JpaRepository<AppUser,Long> 
{
    Optional<AppUser> findByUserName(String userName);

    boolean existsByUserName(String userName);


}
