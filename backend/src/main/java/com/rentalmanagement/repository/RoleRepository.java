package com.rentalmanagement.repository;

import com.rentalmanagement.constant.RoleName;
import com.rentalmanagement.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
