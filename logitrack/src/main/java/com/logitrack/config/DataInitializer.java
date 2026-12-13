package com.logitrack.config;

import com.logitrack.model.Usuario;
import com.logitrack.model.enums.EstadoUsuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (usuarioRepository.existsByUsername(adminUsername)) {
            return;
        }
        Usuario admin = new Usuario();
        admin.setNombre("Administrador LogiTrack");
        admin.setDocumento("1000000000");
        admin.setEmail("admin@logitrack.com");
        admin.setUsername(adminUsername);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRol(Rol.ADMIN);
        admin.setEstado(EstadoUsuario.ACEPTADO);
        usuarioRepository.save(admin);
        log.info("Usuario administrador '{}' creado", adminUsername);
    }
}