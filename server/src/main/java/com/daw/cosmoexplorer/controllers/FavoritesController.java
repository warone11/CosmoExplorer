package com.daw.cosmoexplorer.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.dto.FavoriteDTO;
import com.daw.cosmoexplorer.model.Favorite;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.FavoriteRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;

@RestController
@RequestMapping("/api/favorites")
@Transactional
public class FavoritesController {
    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    public FavoritesController(FavoriteRepository favoriteRepository, UserRepository userRepository){
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
    }
    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
    private ResponseEntity<?> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }

    // 1. Favoritos del usuario (más recientes primero)
    @GetMapping
    public ResponseEntity<List<FavoriteDTO>> getMyFavorites(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        List<FavoriteDTO> favorites = favoriteRepository.findByUser(currentUser).stream()
                .sorted((a, b) -> b.createdAt.compareTo(a.createdAt))
                .map(FavoriteDTO::from)
                .toList();
        return ResponseEntity.ok(favorites);
    }

    // 2. Guardar una imagen de la NASA como favorita para ese usuario.
    // Si ya la tenía guardada devuelve la existente (así el botón del cliente es idempotente).
    @PostMapping
    public ResponseEntity<?> addFavorite(@RequestBody Favorite favoriteRequest, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (favoriteRequest.nasaDate == null || favoriteRequest.title == null || favoriteRequest.url == null) {
            return error(HttpStatus.BAD_REQUEST, "Faltan datos de la publicación (fecha, título o url)");
        }

        var existing = favoriteRepository.findFirstByUserAndNasaDate(currentUser, favoriteRequest.nasaDate);
        if (existing.isPresent()) {
            return ResponseEntity.ok(FavoriteDTO.from(existing.get()));
        }

        Favorite favorite = new Favorite();
        favorite.user=currentUser;
        favorite.nasaDate=favoriteRequest.nasaDate;
        favorite.title=favoriteRequest.title;
        favorite.url=favoriteRequest.url;
        // la columna no admite null y algunas publicaciones llegan sin explicación
        favorite.explanation=favoriteRequest.explanation != null ? favoriteRequest.explanation : "";
        favorite.createdAt=LocalDateTime.now();

        Favorite saved = favoriteRepository.save(favorite);
        return ResponseEntity.status(HttpStatus.CREATED).body(FavoriteDTO.from(saved));
    }

    // 3. Eliminar un favorito comprobando que pertenece al usuario
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFavorite(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        Favorite favorite = favoriteRepository.findById(id).orElse(null);
        if (favorite == null) {
            return error(HttpStatus.NOT_FOUND, "Favorito no encontrado");
        }

        if (!favorite.user.id.equals(currentUser.id)) {
            return error(HttpStatus.FORBIDDEN, "No tienes permiso para eliminar este favorito.");
        }

        favoriteRepository.delete(favorite);
        return ResponseEntity.noContent().build();
    }
}
