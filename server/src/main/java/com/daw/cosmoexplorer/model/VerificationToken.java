package com.daw.cosmoexplorer.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public TokenPurpose purpose;

    @Column(nullable = false)
    public LocalDateTime expiresAt;

    @Column(nullable = false)
    public boolean used = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
