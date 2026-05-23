package com.biotech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo JSON do PUT /api/usuarios/perfil — só o nome pode ser alterado. */
public record PerfilRequest(
        @NotBlank @Size(min = 3, max = 80) String nome
) {}
