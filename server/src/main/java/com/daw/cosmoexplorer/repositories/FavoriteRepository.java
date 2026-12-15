package com.daw.cosmoexplorer.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.Favorite;
import com.daw.cosmoexplorer.model.User;

public interface FavoriteRepository extends JpaRepository<Favorite, Long>{
    public List<Favorite> findByUser(User user);
        long countByCreatedAtAfter(LocalDateTime date);
}
