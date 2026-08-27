package com.educonnect.api.controller;

import com.educonnect.api.dto.request.EstudianteRequestDTO;
import com.educonnect.api.dto.response.EstudianteResponseDTO;
import com.educonnect.api.service.EstudianteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
public class EstudianteController {

    private final EstudianteService estudianteService;

    @PostMapping
    public ResponseEntity<EstudianteResponseDTO> registrar(@Valid @RequestBody EstudianteRequestDTO dto) {
        log.info("POST /api/estudiantes email={}", dto.email());
        EstudianteResponseDTO response = estudianteService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<EstudianteResponseDTO>> listar() {
        log.info("GET /api/estudiantes");
        return ResponseEntity.ok(estudianteService.listar());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/estudiantes/{}", id);
        estudianteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
