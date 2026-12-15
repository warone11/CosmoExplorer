package com.daw.cosmoexplorer.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.Role;
import com.daw.cosmoexplorer.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    long countByEnabledTrue();
    long countByEnabledFalse();
    long countByRole(Role role);
}
