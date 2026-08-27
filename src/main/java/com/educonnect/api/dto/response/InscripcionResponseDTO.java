package com.educonnect.api.dto.response;

import java.time.LocalDateTime;

public record InscripcionResponseDTO(
        Long id,
        String estudiante,
        String curso,
        LocalDateTime fechaInscripcion,
        String estado
) {}
