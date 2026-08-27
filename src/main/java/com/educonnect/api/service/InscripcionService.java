package com.educonnect.api.service;

import com.educonnect.api.dto.request.InscripcionRequestDTO;
import com.educonnect.api.dto.response.InscripcionResponseDTO;
import com.educonnect.api.entity.Curso;
import com.educonnect.api.entity.Inscripcion;
import com.educonnect.api.entity.Usuario;
import com.educonnect.api.exception.ResourceNotFoundException;
import com.educonnect.api.repository.CursoRepository;
import com.educonnect.api.repository.InscripcionRepository;
import com.educonnect.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;

    @Transactional
    public InscripcionResponseDTO inscribir(InscripcionRequestDTO dto) {
        log.info("Inscribiendo estudiante {} en curso {}", dto.estudianteId(), dto.cursoId());
        Usuario estudiante = usuarioRepository.findById(dto.estudianteId())
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado con id " + dto.estudianteId()));
        Curso curso = cursoRepository.findById(dto.cursoId())
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id " + dto.cursoId()));

        Inscripcion inscripcion = Inscripcion.builder()
                .estudiante(estudiante)
                .curso(curso)
                .fechaInscripcion(LocalDateTime.now())
                .estado("ACTIVO")
                .build();
        try {
            Inscripcion guardada = inscripcionRepository.save(inscripcion);
            log.info("Inscripción creada id={} estudiante={} curso={}", guardada.getId(), estudiante.getEmail(), curso.getCodigo());
            return toResponse(guardada);
        } catch (Exception ex) {
            log.error("Error procesando inscripción", ex);
            throw ex;
        }
    }

    @Transactional
    public void cancelar(Long id) {
        log.info("Cancelando inscripción id={}", id);
        Inscripcion inscripcion = inscripcionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscripción no encontrada con id " + id));
        inscripcionRepository.delete(inscripcion);
        log.info("Inscripción cancelada id={}", id);
    }

    @Transactional(readOnly = true)
    public List<InscripcionResponseDTO> listarPorCurso(Long cursoId) {
        log.info("Listando inscripciones por curso {}", cursoId);
        // Validar existencia del curso para dar 404 claro
        if (!cursoRepository.existsById(cursoId)) {
            throw new ResourceNotFoundException("Curso no encontrado con id " + cursoId);
        }
        return inscripcionRepository.findByCursoIdWithDetails(cursoId).stream()
                .map(this::toResponse)
                .toList();
    }

    private InscripcionResponseDTO toResponse(Inscripcion i) {
        return new InscripcionResponseDTO(
                i.getId(),
                i.getEstudiante().getNombre(),
                i.getCurso().getTitulo(),
                i.getFechaInscripcion(),
                i.getEstado()
        );
    }
}
