package com.daw.cosmoexplorer.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.daw.cosmoexplorer.model.Role;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.UserRepository;

/**
 * Le dice a Spring Security cómo cargar un usuario de nuestra base de datos.
 * Sin este bean, AuthenticationManager.authenticate() no puede validar el login.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        String roleName = (user.role != null) ? user.role.name : Role.ROLE_USER;

        return org.springframework.security.core.userdetails.User
                .withUsername(user.username)
                .password(user.password)
                .disabled(!user.enabled)
                .authorities(roleName)
                .build();
    }
}
