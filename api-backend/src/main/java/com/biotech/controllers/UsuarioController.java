package com.biotech.controllers;

import com.biotech.dto.PerfilRequest;
import com.biotech.dto.UsuarioResponse;
import com.biotech.services.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Controller do perfil do usuário logado.
 * Exige header X-User-Email (enviado pelo api.js após o login).
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // GET /api/usuarios/me — retorna nome, e-mail, telefone etc. para exibir no app.
    @GetMapping("/me")
    public UsuarioResponse me(@RequestHeader("X-User-Email") String email) {
        return usuarioService.obterPerfil(email);
    }

    // PUT /api/usuarios/perfil — atualiza o nome exibido no Bio-Tech.
    @PutMapping("/perfil")
    public UsuarioResponse atualizarPerfil(
            @RequestHeader("X-User-Email") String email,
            @Valid @RequestBody PerfilRequest request) {
        return usuarioService.atualizarPerfil(email, request);
    }
}
