package com.daw.cosmoexplorer.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.TokenPurpose;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.model.VerificationToken;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);

    void deleteByUserAndPurpose(User user, TokenPurpose purpose);
}
