package com.daw.cosmoexplorer.controllers;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.model.Favorite;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.FavoriteRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;

@RestController
@RequestMapping("/api/favorites")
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
    @GetMapping
    public ResponseEntity<List<Favorite>> getMyFavorites(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        List<Favorite> favorites = favoriteRepository.findByUser(currentUser);
        return ResponseEntity.ok(favorites);
    }

    // 2. Guardar una imagen de la NASA como favorita para ese usuario
    @PostMapping
    public ResponseEntity<Favorite> addFavorite(@RequestBody Favorite favoriteRequest, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        Favorite favorite = new Favorite();
        favorite.user=currentUser;
        favorite.nasaDate=favoriteRequest.nasaDate;
        favorite.title=favoriteRequest.title;
        favorite.url=favoriteRequest.url;
        favorite.explanation=favoriteRequest.explanation;
        favorite.createdAt=LocalDateTime.now();

        Favorite saved = favoriteRepository.save(favorite);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 3. Eliminar un favorito comprobando que pertenece al usuario
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFavorite(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Favorito no encontrado"));

        if (!favorite.user.id.equals(currentUser.id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No tienes permiso para eliminar este favorito.");
        }

        favoriteRepository.delete(favorite);
        return ResponseEntity.noContent().build();
    }
}
