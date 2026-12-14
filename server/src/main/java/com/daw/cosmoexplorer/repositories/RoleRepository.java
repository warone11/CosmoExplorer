package com.daw.cosmoexplorer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.cosmoexplorer.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long>{
    
}
