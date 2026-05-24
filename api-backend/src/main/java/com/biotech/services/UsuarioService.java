package com.biotech.services;

import com.biotech.dto.*;
import com.biotech.entities.Usuario;
import com.biotech.repositories.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

/**
 * Regras de negócio de usuário: cadastro, login, perfil e senha.
 * Acessa o banco H2 via UsuarioRepository (não expõe HTTP diretamente).
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioResponse cadastrar(CadastroRequest req) {
        String email = normalizarEmail(req.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está cadastrado.");
        }

        Usuario usuario = new Usuario(
                req.nome().trim(),
                email,
                req.telefone(),
                parseData(req.dataNascimento()),
                req.senha()
        );
        usuario.registrarVisita();
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public UsuarioResponse login(LoginRequest req) {
        Usuario usuario = buscarPorEmail(req.email());
        // Comparação direta (projeto acadêmico; em produção usaria hash BCrypt).
        if (!usuario.getSenha().equals(req.senha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }
        usuario.registrarVisita();
        usuarioRepository.save(usuario);
        return UsuarioResponse.from(usuario);
    }

    public void redefinirSenha(RedefinirSenhaRequest req) {
        Usuario usuario = buscarPorEmail(req.email());
        usuario.setSenha(req.senha());
        usuarioRepository.save(usuario);
    }

    public UsuarioResponse obterPerfil(String emailHeader) {
        return UsuarioResponse.from(buscarPorEmail(emailHeader));
    }

    public UsuarioResponse atualizarPerfil(String emailHeader, PerfilRequest req) {
        Usuario usuario = buscarPorEmail(emailHeader);
        usuario.atualizarPerfil(req.nome());
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    /** Usado por MedicaoService e pelos controllers para localizar o usuário logado. */
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(normalizarEmail(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail inválido.");
        }
        return email.trim().toLowerCase();
    }

    private LocalDate parseData(String iso) {
        if (iso == null || iso.isBlank()) {
            return null;
        }
        return LocalDate.parse(iso); // Formato yyyy-MM-dd vindo do input type="date".
    }
}
