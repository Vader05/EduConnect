package com.educonnect.api.controller;

import com.educonnect.api.dto.request.InscripcionRequestDTO;
import com.educonnect.api.dto.response.InscripcionResponseDTO;
import com.educonnect.api.service.InscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/inscripciones")
@RequiredArgsConstructor
public class InscripcionController {

    private final InscripcionService inscripcionService;

    @PostMapping
    public ResponseEntity<InscripcionResponseDTO> inscribir(@Valid @RequestBody InscripcionRequestDTO dto) {
        log.info("POST /api/inscripciones estudiante={} curso={}", dto.estudianteId(), dto.cursoId());
        InscripcionResponseDTO response = inscripcionService.inscribir(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/curso/{id}")
    public ResponseEntity<List<InscripcionResponseDTO>> listarPorCurso(@PathVariable Long id) {
        log.info("GET /api/inscripciones/curso/{}", id);
        return ResponseEntity.ok(inscripcionService.listarPorCurso(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        log.info("DELETE /api/inscripciones/{}", id);
        inscripcionService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
