package com.daw.cosmoexplorer.controllers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.config.JwtUtils;
import com.daw.cosmoexplorer.dto.UserDTO;
import com.daw.cosmoexplorer.model.Role;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.RoleRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;
import com.daw.cosmoexplorer.services.AuthTokenService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthTokenService authTokenService;

    @Autowired
    private RoleRepository roleRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User newUser) {
        if (newUser.username == null || newUser.username.isBlank()
                || newUser.email == null || newUser.email.isBlank()
                || newUser.password == null || newUser.password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Usuario, correo y contraseña son obligatorios."));
        }

        // Verificar si el usuario o email ya existen
        if (userRepository.existsByUsername(newUser.username)) {
            return ResponseEntity.badRequest().body(Map.of("error", "El nombre de usuario ya está en uso."));
        }

        if (userRepository.existsByEmail(newUser.email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "El correo electrónico ya está registrado."));
        }

        Role userRole = roleRepository.findByName(Role.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("Rol ROLE_USER no encontrado en la base de datos"));

        // No nos fiamos de lo que venga en el JSON: rol, estado y fecha los fija el servidor
        User user = new User();
        user.username = newUser.username.trim();
        user.email = newUser.email.trim();
        user.password = passwordEncoder.encode(newUser.password);
        user.role = userRole;
        user.enabled = false; // se activa al confirmar el correo
        user.createdAt = LocalDateTime.now();
        userRepository.save(user);

        try {
            authTokenService.sendAccountConfirmationEmail(user);
        } catch (MailException e) {
            System.err.println("Error al enviar el correo de confirmación: " + e.getMessage());
            return ResponseEntity.ok(Map.of("message",
                    "Cuenta creada, pero no se pudo enviar el correo de confirmación. Contacta con un administrador."));
        }

        return ResponseEntity.ok(Map.of("message",
                "Usuario registrado. Revisa tu correo para activar la cuenta."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody User loginRequest) {
        // Autenticar con Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username,
                        loginRequest.password
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Generar el token JWT
        String jwt = jwtUtils.generateToken(authentication.getName());

        Map<String, String> response = new HashMap<>();
        response.put("token", jwt);
        response.put("type", "Bearer");
        response.put("username", authentication.getName());

        return ResponseEntity.ok(response);
    }
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        // El objeto Authentication contiene el username extraído del token JWT por el filtro
        String username = authentication.getName();
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Devolvemos un DTO: sin contraseña y sin la lista de favoritos (evita recursión infinita al serializar)
        return ResponseEntity.ok(UserDTO.from(user));
    }
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        // Al ser JWT stateless, el cliente elimina el token. 
        // Aquí el backend confirma la acción de cierre de sesión.
        return ResponseEntity.ok(Map.of("message", "Sesión cerrada exitosamente"));
    }
    @GetMapping("/confirm")
    public ResponseEntity<String> confirmAccount(@RequestParam String token) {
        authTokenService.confirmAccount(token);
        return ResponseEntity.ok("Cuenta confirmada correctamente. Ya puedes iniciar sesión.");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        authTokenService.sendPasswordResetEmail(email);
        return ResponseEntity.ok("Si el correo está registrado, recibirás un enlace para restablecer tu contraseña.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @RequestParam String token,
            @RequestBody Map<String, String> body
    ) {
        String newPassword = body.get("newPassword");
        if (newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body("La nueva contraseña no puede estar vacía.");
        }
        authTokenService.resetPassword(token, newPassword);
        return ResponseEntity.ok("Contraseña actualizada correctamente.");
    }
}
