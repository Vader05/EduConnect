package com.educonnect.api.controller;

import com.educonnect.api.dto.request.CursoRequestDTO;
import com.educonnect.api.dto.response.CursoResponseDTO;
import com.educonnect.api.service.CursoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService cursoService;

    @PostMapping
    public ResponseEntity<CursoResponseDTO> crear(@Valid @RequestBody CursoRequestDTO dto) {
        log.info("POST /api/cursos codigo={}", dto.codigo());
        CursoResponseDTO response = cursoService.crearCurso(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CursoResponseDTO>> listar() {
        log.info("GET /api/cursos");
        return ResponseEntity.ok(cursoService.listarCursos());
    }
}
