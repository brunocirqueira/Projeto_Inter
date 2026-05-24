package com.biotech.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo JSON do PUT /api/auth/redefinir-senha (Rsenha.html). */
public record RedefinirSenhaRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 128) String senha
) {}
