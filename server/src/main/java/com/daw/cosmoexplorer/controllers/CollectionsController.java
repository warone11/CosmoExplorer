package com.daw.cosmoexplorer.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    @GetMapping
    public ResponseEntity<List<Collection>> getMyCollections(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        List<Collection> collections = collectionsRepository.findByUser(currentUser);
        return ResponseEntity.ok(collections);
    }
    @PostMapping
    public ResponseEntity<Collection> addCollection(@RequestBody Collection collectionRequest, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = new Collection();
        collection.name=collectionRequest.name;
        collection.user=currentUser;
        collection.createdAt=collectionRequest.createdAt;
        collection.description=collectionRequest.description;

        Collection saved = collectionsRepository.save(collection);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCollection(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Colección no encontrada"));
        if (!collection.user.id.equals(currentUser.id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No tienes permiso para eliminar esta colección");
        }
        collectionsRepository.delete(collection);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<Collection> updateCollection(@PathVariable Long id, @RequestBody Collection collectionRequest, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Colección no encontrada"));
        if (!collection.user.id.equals(currentUser.id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        collection.name = collectionRequest.name;
        collection.description = collectionRequest.description;
        Collection saved = collectionsRepository.save(collection);
        return ResponseEntity.ok(saved);
    }
    @PostMapping("/{id}/favorites/{favoriteId}")
    public ResponseEntity<?> addFavoriteToCollection(@PathVariable Long id, @PathVariable Long favoriteId, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Colección no encontrada"));
        if (!collection.user.id.equals(currentUser.id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Favorite favorite = favoriteRepository.findById(favoriteId).orElse(null);
        if (favorite == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Favorito no encontrado");
        }
        var collItem =collectionItemRepository.save(new CollectionItem(collection, favorite));
        collection.AddFavorite(collItem);
        favorite.AddCollection(collItem);
        return ResponseEntity.ok().build();
    }
    @DeleteMapping("/{id}/favorites/{favoriteId}")
    public ResponseEntity<?> removeFavoriteFromCollection(@PathVariable Long id, @PathVariable Long favoriteId, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Collection collection = collectionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Colección no encontrada"));
        if (!collection.user.id.equals(currentUser.id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Favorite favorite = favoriteRepository.findById(favoriteId).orElse(null);
        if (favorite == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Favorito no encontrado");
        }
        CollectionItem collectionItem = collectionItemRepository.findByCollectionAndFavorite(collection, favorite).orElse(null);
        if (collectionItem == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Favorito no encontrado en la colección");
        }
        collectionItemRepository.delete(collectionItem);
        return ResponseEntity.ok().build();

    }
    @GetMapping("/{id}")
    public ResponseEntity<Collection> getSpecificCollection(@RequestParam Long id) {
        Collection collection = collectionsRepository.findById(id).orElse(null);
        if (collection == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(collection);
    }   
    
    
    
    

    
}
