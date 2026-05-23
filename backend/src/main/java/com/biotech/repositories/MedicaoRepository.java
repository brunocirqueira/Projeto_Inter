package com.biotech.repositories;

import com.biotech.entities.Medicao;
import com.biotech.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Camada de acesso ao banco para a entidade Medicao.
 */
public interface MedicaoRepository extends JpaRepository<Medicao, Long> {

    // Histórico do usuário, mais recente primeiro (tela Bio-Tech).
    List<Medicao> findByUsuarioOrderByDataExameDesc(Usuario usuario);

    // Usado em limparHistorico — apaga todas as medições de um usuário.
    void deleteByUsuario(Usuario usuario);
}
