package com.daw.cosmoexplorer.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.password;

public interface UserRepository extends JpaRepository<password, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<password> findByUsername(String username);
}
