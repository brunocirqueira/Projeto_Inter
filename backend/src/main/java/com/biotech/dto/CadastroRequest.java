package com.biotech.dto;

import jakarta.validation.constraints.*;

/**
 * Corpo JSON do POST /api/auth/cadastro.
 * @Valid no controller rejeita dados inválidos antes de salvar no banco.
 */
public record CadastroRequest(
        @NotBlank @Size(min = 3, max = 80) String nome,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 20) String telefone,
        String dataNascimento, // ISO yyyy-MM-dd ou vazio.
        @NotBlank @Size(min = 8, max = 128) String senha
) {}
