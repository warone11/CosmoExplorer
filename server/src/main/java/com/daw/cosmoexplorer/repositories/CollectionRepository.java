package com.daw.cosmoexplorer.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.Collection;
import com.daw.cosmoexplorer.model.User;

public interface CollectionRepository extends JpaRepository<Collection, Long>{
    List<Collection> findByUser(User user);
}
