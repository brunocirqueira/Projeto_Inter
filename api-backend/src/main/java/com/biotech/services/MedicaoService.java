package com.biotech.services;

import com.biotech.dto.MedicaoResponse;
import com.biotech.dto.NovaMedicaoRequest;
import com.biotech.entities.Medicao;
import com.biotech.entities.Usuario;
import com.biotech.repositories.MedicaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Regras de negócio das avaliações antropométricas.
 * Orquestra usuário + medição + cálculos (via entidade Medicao).
 */
@Service
public class MedicaoService {

    private final MedicaoRepository medicaoRepository;
    private final UsuarioService usuarioService;

    public MedicaoService(MedicaoRepository medicaoRepository, UsuarioService usuarioService) {
        this.medicaoRepository = medicaoRepository;
        this.usuarioService = usuarioService;
    }

    public List<MedicaoResponse> listar(String email) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        return medicaoRepository.findByUsuarioOrderByDataExameDesc(usuario).stream()
                .map(MedicaoResponse::from)
                .toList();
    }

    public MedicaoResponse criar(String email, NovaMedicaoRequest req) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        // Medicao.criarAvaliacao chama o calculador (IMC, TMB, gordura, água).
        Medicao medicao = Medicao.criarAvaliacao(
                usuario,
                req.pesoKg(),
                req.alturaCm(),
                req.idade(),
                req.sexo()
        );
        usuario.adicionarMedicao(medicao);
        return MedicaoResponse.from(medicaoRepository.save(medicao));
    }

    @Transactional // Garante consistência ao remover da lista e do banco.
    public void remover(String email, Long id) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        Medicao medicao = medicaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medição não encontrada."));
        if (!medicao.getUsuario().getId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Medição não pertence ao usuário.");
        }
        usuario.removerMedicao(medicao);
        medicaoRepository.delete(medicao);
    }

    @Transactional
    public void limparHistorico(String email) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        medicaoRepository.deleteByUsuario(usuario);
        usuario.getMedicoes().clear();
    }
}
