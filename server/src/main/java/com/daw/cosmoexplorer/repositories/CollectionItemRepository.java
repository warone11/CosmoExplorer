package com.daw.cosmoexplorer.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.Collection;
import com.daw.cosmoexplorer.model.CollectionItem;
import com.daw.cosmoexplorer.model.Favorite;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long>{
    Optional<CollectionItem> findByCollectionAndFavorite(Collection collection, Favorite favorite);
}
