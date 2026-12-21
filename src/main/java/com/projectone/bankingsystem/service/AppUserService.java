package com.projectone.bankingsystem.service;

import com.projectone.bankingsystem.entity.AppUser;
import com.projectone.bankingsystem.repository.AppUserRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class AppUserService
{

    private final AppUserRepo appUserRepo;

   public AppUserService(AppUserRepo appUserRepo)
   {
       this.appUserRepo=appUserRepo;
   }

   public Page<AppUser> getAllUser(Pageable pageable)
   {
       return appUserRepo.findAll(pageable);
   }




}
