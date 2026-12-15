package com.daw.cosmoexplorer.config;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

    // Clave secreta (en producción, guárdala en application.properties o variables de entorno)
    // acepta app.jwt.secret (lo que genera PropertiesGenerator) o jwt.secret (nombre antiguo)
    @Value("${app.jwt.secret:${jwt.secret}}")
    private String jwtSecret;
    private final int jwtExpirationMs = 86400000; // 24 horas

    private SecretKey key() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(key())
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parser().verifyWith(key()).build().parse(authToken);
            return true;
        } catch (JwtException e) {
            System.err.println("Token JWT inválido: " + e.getMessage());
        }
        return false;
    }
}
