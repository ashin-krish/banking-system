package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppUserRepo extends JpaRepository<AppUser,Long> 
{
    Optional<AppUser> findByUserName(String userName);
    boolean existsByUserName(String userName);

    @Query("SELECT u from AppUser u where u.userName = :username")
    Optional<AppUser> getUserByUserName(@Param("username") String username);

    @Query(value = "select * from app_user where user_name = :username",nativeQuery = true)
    Optional<AppUser> getByUserNameByNative(@Param("username") String username);


    Page<AppUser> findAll(Pageable pageable);


}
