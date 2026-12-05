package com.daw.cosmoexplorer.model;

import java.security.AuthProvider;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@ToString 
@Getter 
@Setter 
@NoArgsConstructor
@Table(
    name = "user_auth_providers",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"provider", "provider_user_id"}
        ),
        @UniqueConstraint(
            columnNames = {"user_id", "provider"}
        )
    }
)
public class UserAuthProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public AuthProvider provider;

    @Column(name = "provider_user_id", nullable = false)
    public String providerUserId;
}
