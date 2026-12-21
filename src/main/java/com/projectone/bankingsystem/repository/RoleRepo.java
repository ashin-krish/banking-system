package com.projectone.bankingsystem.repository;

import com.projectone.bankingsystem.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepo extends JpaRepository<Role,Long> {
}
