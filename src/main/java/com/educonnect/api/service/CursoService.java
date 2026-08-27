package com.educonnect.api.service;

import com.educonnect.api.dto.request.CursoRequestDTO;
import com.educonnect.api.dto.response.CursoResponseDTO;
import com.educonnect.api.entity.Curso;
import com.educonnect.api.repository.CursoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;

    @Transactional
    public CursoResponseDTO crearCurso(CursoRequestDTO dto) {
        log.info("Creando curso con codigo {}", dto.codigo());
        cursoRepository.findByCodigo(dto.codigo()).ifPresent(c -> {
            log.warn("Intento de crear curso duplicado {}", dto.codigo());
            throw new IllegalArgumentException("El código ya existe: " + dto.codigo());
        });
        Curso curso = Curso.builder()
                .codigo(dto.codigo())
                .titulo(dto.titulo())
                .descripcion(dto.descripcion())
                .build();
        Curso guardado = cursoRepository.save(curso);
        log.info("Curso creado {}", guardado.getCodigo());
        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<CursoResponseDTO> listarCursos() {
        log.info("Listando cursos");
        return cursoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private CursoResponseDTO toResponse(Curso c) {
        return new CursoResponseDTO(c.getId(), c.getCodigo(), c.getTitulo(), c.getDescripcion());
    }
}
