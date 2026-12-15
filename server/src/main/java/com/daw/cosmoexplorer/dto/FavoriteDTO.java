package com.daw.cosmoexplorer.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.daw.cosmoexplorer.model.Favorite;

/** Vista segura de un favorito: sin el usuario (evita exponer la contraseña y la recursión infinita). */
public record FavoriteDTO(
        Long id,
        LocalDate nasaDate,
        String title,
        String explanation,
        String url,
        LocalDateTime createdAt
) {
    public static FavoriteDTO from(Favorite f) {
        return new FavoriteDTO(f.id, f.nasaDate, f.title, f.explanation, f.url, f.createdAt);
    }
}
