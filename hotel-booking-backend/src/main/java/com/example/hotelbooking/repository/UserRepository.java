package com.example.hotelbooking.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.AdminApprovalStatus;
import com.example.hotelbooking.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole(Role role);

    Optional<User> findFirstByRole(Role role);

    List<User> findByRoleAndAdminApprovalStatus(Role role, AdminApprovalStatus adminApprovalStatus);

    long countByRoleAndAdminApprovalStatus(Role role, AdminApprovalStatus adminApprovalStatus);
}
