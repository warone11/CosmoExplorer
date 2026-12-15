package com.daw.cosmoexplorer.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.dto.CollectionDTO;
import com.daw.cosmoexplorer.dto.PageDTO;
import com.daw.cosmoexplorer.model.Collection;
import com.daw.cosmoexplorer.model.CollectionItem;
import com.daw.cosmoexplorer.model.Favorite;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.CollectionItemRepository;
import com.daw.cosmoexplorer.repositories.CollectionRepository;
import com.daw.cosmoexplorer.repositories.FavoriteRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;

@RestController
@RequestMapping("/api/collections")
@Transactional
public class CollectionsController {
    private final CollectionRepository collectionsRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final CollectionItemRepository collectionItemRepository;
    public CollectionsController(CollectionRepository collectionsRepository, UserRepository userRepository, FavoriteRepository favoriteRepository, CollectionItemRepository collectionItemRepository) {
        this.collectionsRepository = collectionsRepository;
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.collectionItemRepository = collectionItemRepository;
    }
    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
    // errores en formato {"error": "..."} para que el cliente los muestre tal cual
    private ResponseEntity<?> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
    private boolean isOwner(Collection collection, User user) {
        return collection.user != null && collection.user.id.equals(user.id);
    }

    // Mis colecciones (públicas y privadas)
    @GetMapping
    public ResponseEntity<List<CollectionDTO>> getMyCollections(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        List<CollectionDTO> collections = collectionsRepository.findByUser(currentUser).stream()
                .sorted((a, b) -> b.id.compareTo(a.id))
                .map(CollectionDTO::from)
                .toList();
        return ResponseEntity.ok(collections);
    }

    // Colecciones compartidas por la comunidad. Devuelve {content, page, totalPages, totalElements};
    // la primera página es la 0. Con ?includeMine=false se excluyen las del propio usuario.
    @GetMapping("/public")
    public PageDTO<CollectionDTO> getPublicCollections(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "true") boolean includeMine,
            Authentication authentication) {
        PageRequest pageRequest = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<Collection> result = includeMine
                ? collectionsRepository.findBySharedTrue(pageRequest)
                : collectionsRepository.findBySharedTrueAndUserNot(getCurrentUser(authentication), pageRequest);
        return new PageDTO<>(
                result.getContent().stream().map(CollectionDTO::from).toList(),
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements());
    }

    // Una colección concreta: la ve su dueño o cualquiera si está compartida
    @GetMapping("/{id}")
    public ResponseEntity<?> getSpecificCollection(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id).orElse(null);
        // si es privada y no es del usuario se responde 404 para no revelar que existe
        if (collection == null || (!Boolean.TRUE.equals(collection.shared) && !isOwner(collection, currentUser))) {
            return error(HttpStatus.NOT_FOUND, "Colección no encontrada");
        }
        return ResponseEntity.ok(CollectionDTO.from(collection));
    }

    @PostMapping
    public ResponseEntity<?> addCollection(@RequestBody Collection collectionRequest, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        if (collectionRequest.name == null || collectionRequest.name.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, "El nombre de la colección es obligatorio");
        }
        Collection collection = new Collection();
        collection.name=collectionRequest.name.trim();
        collection.user=currentUser;
        collection.createdAt=LocalDateTime.now();
        collection.description=collectionRequest.description;
        collection.shared=Boolean.TRUE.equals(collectionRequest.shared);

        Collection saved = collectionsRepository.save(collection);
        return ResponseEntity.status(HttpStatus.CREATED).body(CollectionDTO.from(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCollection(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id).orElse(null);
        if (collection == null) {
            return error(HttpStatus.NOT_FOUND, "Colección no encontrada");
        }
        if (!isOwner(collection, currentUser)) {
            return error(HttpStatus.FORBIDDEN, "No tienes permiso para eliminar esta colección");
        }
        collectionsRepository.delete(collection);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCollection(@PathVariable Long id, @RequestBody Collection collectionRequest, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id).orElse(null);
        if (collection == null) {
            return error(HttpStatus.NOT_FOUND, "Colección no encontrada");
        }
        if (!isOwner(collection, currentUser)) {
            return error(HttpStatus.FORBIDDEN, "No tienes permiso para editar esta colección");
        }
        if (collectionRequest.name == null || collectionRequest.name.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, "El nombre de la colección es obligatorio");
        }
        collection.name = collectionRequest.name.trim();
        collection.description = collectionRequest.description;
        if (collectionRequest.shared != null) {
            collection.shared = collectionRequest.shared;
        }
        Collection saved = collectionsRepository.save(collection);
        return ResponseEntity.ok(CollectionDTO.from(saved));
    }

    @PostMapping("/{id}/favorites/{favoriteId}")
    public ResponseEntity<?> addFavoriteToCollection(@PathVariable Long id, @PathVariable Long favoriteId, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id).orElse(null);
        if (collection == null) {
            return error(HttpStatus.NOT_FOUND, "Colección no encontrada");
        }
        if (!isOwner(collection, currentUser)) {
            return error(HttpStatus.FORBIDDEN, "No tienes permiso para modificar esta colección");
        }
        Favorite favorite = favoriteRepository.findById(favoriteId).orElse(null);
        // solo se pueden añadir favoritos propios
        if (favorite == null || !favorite.user.id.equals(currentUser.id)) {
            return error(HttpStatus.NOT_FOUND, "Favorito no encontrado");
        }
        if (collectionItemRepository.findByCollectionAndFavorite(collection, favorite).isPresent()) {
            return error(HttpStatus.CONFLICT, "Ese favorito ya está en la colección");
        }
        var collItem = collectionItemRepository.save(new CollectionItem(collection, favorite));
        collection.AddFavorite(collItem);
        favorite.AddCollection(collItem);
        return ResponseEntity.ok(CollectionDTO.from(collection));
    }

    @DeleteMapping("/{id}/favorites/{favoriteId}")
    public ResponseEntity<?> removeFavoriteFromCollection(@PathVariable Long id, @PathVariable Long favoriteId, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id).orElse(null);
        if (collection == null) {
            return error(HttpStatus.NOT_FOUND, "Colección no encontrada");
        }
        if (!isOwner(collection, currentUser)) {
            return error(HttpStatus.FORBIDDEN, "No tienes permiso para modificar esta colección");
        }
        Favorite favorite = favoriteRepository.findById(favoriteId).orElse(null);
        if (favorite == null) {
            return error(HttpStatus.NOT_FOUND, "Favorito no encontrado");
        }
        CollectionItem collectionItem = collectionItemRepository.findByCollectionAndFavorite(collection, favorite).orElse(null);
        if (collectionItem == null) {
            return error(HttpStatus.NOT_FOUND, "Favorito no encontrado en la colección");
        }
        collection.favorites.remove(collectionItem);
        favorite.collections.remove(collectionItem);
        collectionItemRepository.delete(collectionItem);
        return ResponseEntity.ok(CollectionDTO.from(collection));
    }
}
