package com.khan.practice.repository;

import com.khan.practice.model.User;
import com.khan.practice.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    List<User> findByUserRole(UserRole userRole);
    List<User> findByUserRole_RoleNameIgnoreCase(String roleName);

}
