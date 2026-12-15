package com.daw.cosmoexplorer.config;


import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.daw.cosmoexplorer.model.Role;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.RoleRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.redirect-url}")
    private String frontendRedirectUrl;

    public OAuth2AuthenticationSuccessHandler(
            UserRepository userRepository,
            RoleRepository roleRepository,
            JwtUtils jwtUtils,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        String provider = oauthToken.getAuthorizedClientRegistrationId(); // "google" o "github"
        OAuth2User oAuth2User = oauthToken.getPrincipal();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = (String) attributes.get("email");
        String providerId = String.valueOf(attributes.get("sub") != null ? attributes.get("sub") : attributes.get("id"));
        String rawName = (String) attributes.get("name");
        if (rawName == null || rawName.isBlank()) {
            rawName = (String) attributes.get("login");
        }
        if (rawName == null || rawName.isBlank()) {
            rawName = provider + "_" + providerId;
        }

        // Si GitHub no devuelve email público, generamos uno sintético único para no romper NOT NULL / UNIQUE
        String resolvedEmail = (email != null && !email.isBlank())
                ? email
                : provider + "_" + providerId + "@oauth.cosmoexplorer.local";

        final String finalUsernameBase = sanitizeUsername(rawName, provider + "_" + providerId);
        final String finalEmail = resolvedEmail;

        User user = userRepository.findByEmail(finalEmail)
                .orElseGet(() -> createOAuthUser(finalUsernameBase, finalEmail));

        String token = jwtUtils.generateToken(user.getUsername());

        String targetUrl = UriComponentsBuilder.fromUriString(frontendRedirectUrl)
                .queryParam("token", token)
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private User createOAuthUser(String baseUsername, String email) {
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Rol ROLE_USER no encontrado en la base de datos"));

        String uniqueUsername = baseUsername;
        if (userRepository.existsByUsername(uniqueUsername)) {
            uniqueUsername = baseUsername + "_" + UUID.randomUUID().toString().substring(0, 6);
        }

        User newUser = new User();
        newUser.setUsername(uniqueUsername);
        newUser.setEmail(email);
        // Contraseña aleatoria cifrada porque el login ocurre vía proveedor OAuth2
        newUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        newUser.setEnabled(true);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setRole(userRole);

        return userRepository.save(newUser);
    }

    private String sanitizeUsername(String raw, String fallback) {
        String cleaned = raw.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        return cleaned.isBlank() ? fallback : cleaned;
    }
}
