package com.biotech.dto;

import com.biotech.entities.Usuario;

/**
 * JSON de resposta do usuário (sem senha).
 * Usado em login, cadastro e GET /api/usuarios/me.
 */
public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String telefone,
        String dataNascimento
) {
    /** Converte entidade JPA → DTO seguro para o front. */
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNome(),
                u.getEmail(),
                u.getTelefone(),
                u.getDataNascimento() != null ? u.getDataNascimento().toString() : null
        );
    }
}
