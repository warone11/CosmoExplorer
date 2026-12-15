package com.daw.cosmoexplorer.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.UserRepository;
import com.daw.cosmoexplorer.services.AuthTokenService;
import com.daw.cosmoexplorer.services.EmailService;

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
    private EmailService emailService;
    
    @Autowired
    private AuthTokenService authTokenService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User newUser) {
        // Verificar si el usuario o email ya existen
        if (userRepository.existsByUsername(newUser.username)) {
            return ResponseEntity.badRequest().body("Error: El nombre de usuario ya está en uso.");
        }

        if (userRepository.existsByEmail(newUser.email)) {
            return ResponseEntity.badRequest().body("Error: El correo electrónico ya está registrado.");
        }

        // Cifrar la contraseña con BCrypt
        newUser.password=passwordEncoder.encode(newUser.password);
        
        // Por defecto, los registros públicos son usuarios normales (puedes asignar el rol ROLE_USER aquí)
        userRepository.save(newUser);
        emailService.sendEmail(
            newUser.email,
            "¡Bienvenido a CosmoExplorer!",
            "Hola " + newUser.username + ", tu cuenta se ha creado correctamente."
        );

        return ResponseEntity.ok("Usuario registrado exitosamente.");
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
        String jwt = jwtUtils.generateToken(loginRequest.username);

        Map<String, String> response = new HashMap<>();
        response.put("token", jwt);
        response.put("type", "Bearer");
        response.put("username", loginRequest.username);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        // El objeto Authentication contiene el username extraído del token JWT por el filtro
        String username = authentication.getName();
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Limpiar la contraseña antes de enviarla al frontend por seguridad
        user.password=null;

        return ResponseEntity.ok(user);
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
