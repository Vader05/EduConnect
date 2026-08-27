package com.educonnect.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EstudianteRequestDTO(
        @NotBlank(message = "nombre es obligatorio") String nombre,
        @NotBlank(message = "email es obligatorio") @Email(message = "email debe ser válido") String email,
        @NotBlank(message = "password es obligatorio") @Size(min = 8, message = "password mínimo 8 caracteres") String password
) {}
