package com.educonnect.api.service;

import com.educonnect.api.dto.request.EstudianteRequestDTO;
import com.educonnect.api.dto.response.EstudianteResponseDTO;
import com.educonnect.api.entity.Rol;
import com.educonnect.api.entity.Usuario;
import com.educonnect.api.exception.ResourceNotFoundException;
import com.educonnect.api.repository.RolRepository;
import com.educonnect.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EstudianteService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public EstudianteResponseDTO registrar(EstudianteRequestDTO dto) {
        log.info("Registrando estudiante con email {}", dto.email());
        if (usuarioRepository.existsByEmail(dto.email())) {
            log.warn("Intento de registro con email duplicado {}", dto.email());
            throw new IllegalArgumentException("El email ya está registrado");
        }
        Rol rolEstudiante = rolRepository.findByNombre("ROLE_ESTUDIANTE")
                .orElseThrow(() -> new ResourceNotFoundException("Rol ROLE_ESTUDIANTE no encontrado"));

        Usuario usuario = Usuario.builder()
                .nombre(dto.nombre())
                .email(dto.email())
                .password(passwordEncoder.encode(dto.password()))
                .build();
        usuario.getRoles().add(rolEstudiante);
        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Estudiante registrado id={} email={}", guardado.getId(), guardado.getEmail());
        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<EstudianteResponseDTO> listar() {
        log.info("Listando estudiantes");
        return usuarioRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando estudiante id={}", id);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado con id " + id));
        usuarioRepository.delete(usuario);
        log.info("Estudiante eliminado id={}", id);
    }

    private EstudianteResponseDTO toResponse(Usuario u) {
        return new EstudianteResponseDTO(u.getId(), u.getNombre(), u.getEmail());
    }
}
