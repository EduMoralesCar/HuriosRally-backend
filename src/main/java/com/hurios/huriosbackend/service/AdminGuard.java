package com.hurios.huriosbackend.service;

import com.hurios.huriosbackend.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Comprueba en la base de datos que la sesión pertenezca a un administrador. */
@Component
public class AdminGuard {
    private final UserRepository userRepository;

    public AdminGuard(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean esAdmin(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return userRepository.findByEmail(authentication.getName())
                .map(user -> "ADMINISTRADOR".equalsIgnoreCase(user.getRole()))
                .orElse(false);
    }
}
