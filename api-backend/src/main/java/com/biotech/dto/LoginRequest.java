package com.biotech.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Corpo JSON do POST /api/auth/login (login.html). */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String senha
) {}
