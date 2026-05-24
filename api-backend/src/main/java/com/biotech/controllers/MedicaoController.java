package com.biotech.controllers;

import com.biotech.dto.MedicaoResponse;
import com.biotech.dto.NovaMedicaoRequest;
import com.biotech.services.MedicaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST das avaliações antropométricas (peso, altura, IMC, etc.).
 * Expõe rotas em /api/medicoes para o front-end (Bio-Tech.html) consumir via fetch.
 */
@RestController // Marca a classe como API REST: cada método retorna JSON (não página HTML).
@RequestMapping("/api/medicoes") // Prefixo de todas as rotas deste controller.
public class MedicaoController {

    // Regra de negócio fica no Service; o controller só recebe HTTP e delega.
    private final MedicaoService medicaoService;

    // Spring injeta MedicaoService automaticamente (inversão de controle).
    public MedicaoController(MedicaoService medicaoService) {
        this.medicaoService = medicaoService;
    }

    // GET /api/medicoes — lista o histórico de medições do usuário logado.
    @GetMapping
    public List<MedicaoResponse> listar(@RequestHeader("X-User-Email") String email) {
        // O e-mail vem no header porque o projeto não usa JWT/sessão no servidor;
        // o front guarda o login no localStorage e envia esse header em cada requisição.
        return medicaoService.listar(email);
    }

    // POST /api/medicoes — registra uma nova avaliação e calcula IMC, TMB, % gordura, etc.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Retorna HTTP 201 (criado) em vez de 200.
    public MedicaoResponse criar(
            @RequestHeader("X-User-Email") String email,
            @Valid @RequestBody NovaMedicaoRequest request) {
        // @Valid dispara validação do DTO (peso > 0, sexo M/F, etc.) antes de chegar ao service.
        return medicaoService.criar(email, request);
    }

    // DELETE /api/medicoes/{id} — remove uma medição específica do histórico.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204: sucesso sem corpo na resposta.
    public void remover(
            @RequestHeader("X-User-Email") String email,
            @PathVariable Long id) {
        // @PathVariable pega o {id} da URL; o service garante que a medição é do usuário.
        medicaoService.remover(email, id);
    }

    // DELETE /api/medicoes — apaga todo o histórico do usuário (sem {id} na URL).
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void limpar(@RequestHeader("X-User-Email") String email) {
        medicaoService.limparHistorico(email);
    }
}
