package com.daw.cosmoexplorer.services;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.daw.cosmoexplorer.model.TokenPurpose;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.model.VerificationToken;
import com.daw.cosmoexplorer.repositories.UserRepository;
import com.daw.cosmoexplorer.repositories.VerificationTokenRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthTokenService {

    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.backend.url:http://localhost:8080}")
    private String backendUrl;

    public AuthTokenService(
            VerificationTokenRepository tokenRepository,
            UserRepository userRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder
    ) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void sendAccountConfirmationEmail(User user) {
        tokenRepository.deleteByUserAndPurpose(user, TokenPurpose.ACCOUNT_CONFIRMATION);

        VerificationToken vt = new VerificationToken();
        vt.token=UUID.randomUUID().toString();
        vt.purpose=TokenPurpose.ACCOUNT_CONFIRMATION;
        vt.expiresAt=LocalDateTime.now().plusHours(24);
        vt.used=false;
        vt.user=user;
        tokenRepository.save(vt);

        String link = backendUrl + "/api/auth/confirm?token=" + vt.token;
        emailService.sendEmail(
                user.email,
                "Confirma tu cuenta en CosmoExplorer",
                "Hola " + user.username + ", activa tu cuenta en este enlace (caduca en 24h):\n" + link
        );
    }

    @Transactional
    public void confirmAccount(String token) {
        VerificationToken vt = validateToken(token, TokenPurpose.ACCOUNT_CONFIRMATION);
        User user = vt.user;
        user.enabled=true;
        userRepository.save(user);

        vt.used=true;
        tokenRepository.save(vt);
    }

    @Transactional
    public void sendPasswordResetEmail(String email) {
        // Respondemos igual aunque no exista el correo para no revelar usuarios registrados
        userRepository.findByEmail(email).ifPresent(user -> {
            tokenRepository.deleteByUserAndPurpose(user, TokenPurpose.PASSWORD_RESET);

            VerificationToken vt = new VerificationToken();
            vt.token=UUID.randomUUID().toString();
            vt.purpose=TokenPurpose.PASSWORD_RESET;
            vt.expiresAt=LocalDateTime.now().plusMinutes(20);
            vt.used=false;
            vt.user=user;
            tokenRepository.save(vt);

            String link = backendUrl + "/api/auth/reset-password?token=" + vt.token;
            emailService.sendEmail(
                    user.email,
                    "Restablecer contraseña - CosmoExplorer",
                    "Usa este enlace para cambiar tu contraseña (caduca en 20 minutos):\n" + link
            );
        });
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        VerificationToken vt = validateToken(token, TokenPurpose.PASSWORD_RESET);
        User user = vt.user;
        user.password=passwordEncoder.encode(newPassword);
        userRepository.save(user);

        vt.used=true;
        tokenRepository.save(vt);
    }

    private VerificationToken validateToken(String token, TokenPurpose expectedPurpose) {
        VerificationToken vt = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido"));

        if (vt.purpose != expectedPurpose) {
            throw new IllegalArgumentException("El token no corresponde a esta operación");
        }
        if (vt.used) {
            throw new IllegalStateException("El token ya fue utilizado");
        }
        if (vt.expiresAt.isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("El token ha expirado");
        }
        return vt;
    }
}
