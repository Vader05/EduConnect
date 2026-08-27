package com.educonnect.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record InscripcionRequestDTO(
        @NotNull(message = "estudianteId es obligatorio") Long estudianteId,
        @NotNull(message = "cursoId es obligatorio") Long cursoId
) {}
