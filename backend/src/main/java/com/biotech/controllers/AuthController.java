package com.biotech.controllers;

import com.biotech.dto.*;
import com.biotech.services.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Controller de autenticação: cadastro, login e redefinição de senha.
 * Rotas públicas (não exigem header X-User-Email) — usadas por login.html e cadastro.html.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // POST /api/auth/cadastro — cria conta nova (página cadastro.html).
    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED) // 201: usuário criado com sucesso.
    public UsuarioResponse cadastro(@Valid @RequestBody CadastroRequest request) {
        return usuarioService.cadastrar(request);
    }

    // POST /api/auth/login — valida e-mail/senha e retorna dados do usuário (sem JWT).
    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return usuarioService.login(request);
    }

    // PUT /api/auth/redefinir-senha — troca senha (página Rsenha.html).
    @PutMapping("/redefinir-senha")
    public void redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {
        usuarioService.redefinirSenha(request);
    }

}
