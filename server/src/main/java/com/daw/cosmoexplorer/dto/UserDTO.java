package com.daw.cosmoexplorer.dto;

import java.time.LocalDateTime;

import com.daw.cosmoexplorer.model.User;

/**
 * Vista segura de un usuario para el cliente: sin contraseña, sin la lista de
 * favoritos (evita la recursión infinita User <-> Favorite) y con el rol como texto.
 */
public record UserDTO(
        Long id,
        String username,
        String email,
        String role,
        boolean enabled,
        LocalDateTime createdAt
) {
    public static UserDTO from(User u) {
        return new UserDTO(
                u.id,
                u.username,
                u.email,
                u.role != null ? u.role.name : null,
                u.enabled,
                u.createdAt
        );
    }
}
