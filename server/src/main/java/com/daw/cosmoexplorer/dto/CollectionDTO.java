package com.daw.cosmoexplorer.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.daw.cosmoexplorer.model.Collection;

/**
 * Vista segura de una colección para el cliente: incluye el autor (solo id y nombre)
 * y los favoritos que contiene, sin recursiones ni datos privados.
 */
public record CollectionDTO(
        Long id,
        String name,
        String description,
        boolean shared,
        LocalDateTime createdAt,
        Long ownerId,
        String ownerUsername,
        int itemCount,
        List<FavoriteDTO> favorites
) {
    public static CollectionDTO from(Collection c) {
        List<FavoriteDTO> items = c.favorites.stream()
                .filter(i -> i.favorite != null)
                .map(i -> FavoriteDTO.from(i.favorite))
                .toList();
        return new CollectionDTO(
                c.id,
                c.name,
                c.description,
                Boolean.TRUE.equals(c.shared),
                c.createdAt,
                c.user != null ? c.user.id : null,
                c.user != null ? c.user.username : null,
                items.size(),
                items
        );
    }
}
