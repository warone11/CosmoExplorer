package com.daw.cosmoexplorer.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.Collection;
import com.daw.cosmoexplorer.model.User;

public interface CollectionRepository extends JpaRepository<Collection, Long>{
    List<Collection> findByUser(User user);

    // colecciones compartidas por cualquier usuario (la comunidad)
    Page<Collection> findBySharedTrue(Pageable pageable);

    // igual, pero sin las colecciones del usuario indicado
    Page<Collection> findBySharedTrueAndUserNot(User user, Pageable pageable);
}
