package com.daw.cosmoexplorer.controllers;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.AdminStatisticsService;
import com.daw.cosmoexplorer.dto.PageDTO;
import com.daw.cosmoexplorer.dto.StatisticsDTO;
import com.daw.cosmoexplorer.dto.UserDTO;
import com.daw.cosmoexplorer.model.Role;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.RoleRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;



@RestController
@RequestMapping("/api/admin")
public class AdminController {
    final UserRepository userRepository;
    final RoleRepository roleRepository;
    private final AdminStatisticsService statisticsService;
    public AdminController(UserRepository userRepository, RoleRepository roleRepository,AdminStatisticsService statisticsService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.statisticsService = statisticsService;
    }

    // Devuelve {content, page, totalPages, totalElements}; la primera página es la 0
    @GetMapping("/users")
    public PageDTO<UserDTO> getAllUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by("id")
        );
        Page<User> result = userRepository.findAll(pageRequest);
        return new PageDTO<>(
                result.getContent().stream().map(UserDTO::from).toList(),
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(UserDTO.from(u)))
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    // Body: {"role": "ROLE_USER" | "ROLE_ADMIN"}. Devuelve el usuario actualizado
    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> changeRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String roleName = body.get("role");
        User entity = userRepository.findById(id).orElse(null);
        Role role = (roleName == null) ? null : roleRepository.findByName(roleName).orElse(null);
        if (entity == null || role == null) {
            return error(HttpStatus.NOT_FOUND, "Usuario o rol no encontrado");
        }

        // No dejar la aplicación sin administradores
        boolean eraAdmin = entity.role != null && Role.ROLE_ADMIN.equals(entity.role.name);
        if (eraAdmin && !Role.ROLE_ADMIN.equals(role.name) && userRepository.countByRole(entity.role) <= 1) {
            return error(HttpStatus.BAD_REQUEST, "No se puede cambiar el rol del último administrador");
        }

        entity.role = role;
        userRepository.save(entity);
        return ResponseEntity.ok(UserDTO.from(entity));
    }

    // Body: {"enabled": true | false}. Devuelve el usuario actualizado
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<?> modifyUser(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        Boolean enabled = body.get("enabled");
        if (enabled == null) {
            return error(HttpStatus.BAD_REQUEST, "Falta el campo enabled");
        }
        User entity = userRepository.findById(id).orElse(null);
        if (entity == null) {
            return error(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        entity.enabled = enabled;
        userRepository.save(entity);
        return ResponseEntity.ok(UserDTO.from(entity));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        User entity = userRepository.findById(id).orElse(null);
        if (entity == null) {
            return error(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        userRepository.delete(entity);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsDTO> getStatistics() {
        return ResponseEntity.ok(statisticsService.getStatistics());
    }

    private ResponseEntity<?> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }

}
