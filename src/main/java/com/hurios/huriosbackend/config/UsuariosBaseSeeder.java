package com.hurios.huriosbackend.config;

import com.hurios.huriosbackend.entity.User;
import com.hurios.huriosbackend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea al arrancar las cuentas base (administrador y cliente) si todavía no existen.
 * Solo se guarda el hash BCrypt: las contraseñas no se escriben en el repositorio.
 * Una cuenta existente nunca se modifica.
 */
@Component
public class UsuariosBaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UsuariosBaseSeeder.class);

    private final UserRepository userRepository;

    public UsuariosBaseSeeder(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("admin@hurios.local", "Administrador Hurios", "ADMINISTRADOR",
                "$2a$10$7MLV5241NLChbsE/hNZT6OgQzZetyS98pFypWAQYSegSIIeltsAXq");
        crearSiNoExiste("cliente@hurios.local", "Cliente de Prueba", "CLIENTE",
                "$2a$10$6tgHbCqQei8v/C.xfWnW2OEPFQlUmjA.ebWrNEFYGLlDfKRUjaAHq");
    }

    private void crearSiNoExiste(String email, String nombre, String rol, String hash) {
        if (userRepository.findByEmail(email).isPresent()) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setFullName(nombre);
        user.setRole(rol);
        user.setPasswordHash(hash);
        user.setVerified(true);
        userRepository.save(user);
        log.info("Cuenta base creada: {} ({})", email, rol);
    }
}
