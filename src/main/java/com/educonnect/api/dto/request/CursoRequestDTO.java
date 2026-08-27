package com.educonnect.api.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CursoRequestDTO(
        @NotBlank(message = "codigo es obligatorio") String codigo,
        @NotBlank(message = "titulo es obligatorio") String titulo,
        String descripcion
) {}
