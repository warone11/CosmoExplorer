package com.daw.cosmoexplorer.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.daw.cosmoexplorer.model.Role;
import com.daw.cosmoexplorer.repositories.RoleRepository;

/**
 * Crea ROLE_USER y ROLE_ADMIN al arrancar si no existen.
 * El registro y el login con OAuth2 necesitan ROLE_USER en la base de datos.
 */
@Component
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        createIfMissing(Role.ROLE_USER);
        createIfMissing(Role.ROLE_ADMIN);
    }

    private void createIfMissing(String name) {
        if (roleRepository.findByName(name).isEmpty()) {
            Role role = new Role();
            role.name = name;
            roleRepository.save(role);
        }
    }
}
