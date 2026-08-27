package com.educonnect.api.config;

import com.educonnect.api.entity.Rol;
import com.educonnect.api.entity.Usuario;
import com.educonnect.api.repository.RolRepository;
import com.educonnect.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Rol adminRol = rolRepository.findByNombre("ROLE_ADMIN")
                .orElseGet(() -> {
                    log.info("Creando rol ROLE_ADMIN");
                    return rolRepository.save(Rol.builder().nombre("ROLE_ADMIN").build());
                });

        Rol estudianteRol = rolRepository.findByNombre("ROLE_ESTUDIANTE")
                .orElseGet(() -> {
                    log.info("Creando rol ROLE_ESTUDIANTE");
                    return rolRepository.save(Rol.builder().nombre("ROLE_ESTUDIANTE").build());
                });

        if (usuarioRepository.findByEmail("admin@edu.com").isEmpty()) {
            Usuario admin = Usuario.builder()
                    .nombre("Admin")
                    .email("admin@edu.com")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(Set.of(adminRol))
                    .build();
            // Necesita HashSet mutable por @Builder.Default
            admin.setRoles(Set.of(adminRol).stream().collect(java.util.stream.Collectors.toSet()));
            usuarioRepository.save(admin);
            log.info("Seed admin creado admin@edu.com / admin123");
        }

        if (usuarioRepository.findByEmail("est@edu.com").isEmpty()) {
            Usuario est = Usuario.builder()
                    .nombre("Estudiante Demo")
                    .email("est@edu.com")
                    .password(passwordEncoder.encode("12345678"))
                    .roles(Set.of(estudianteRol))
                    .build();
            est.setRoles(Set.of(estudianteRol).stream().collect(java.util.stream.Collectors.toSet()));
            usuarioRepository.save(est);
            log.info("Seed estudiante creado est@edu.com / 12345678");
        }

        // Cursos demo opcionales
        // Se crean vía CursoService si no existen, pero aquí directo para simplificar
        log.info("DataInitializer H2 completado");
    }
}
