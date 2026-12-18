package com.scholarconnect.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);
    List<User> findByRoleAndActiveTrue(UserRole role);
    List<User> findByRole(UserRole role);
    long countByRole(UserRole role);
}
