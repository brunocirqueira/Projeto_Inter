package com.biotech.repositories;

import com.biotech.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Camada de acesso ao banco para a entidade Usuario.
 * Spring Data gera a implementação automaticamente a partir dos nomes dos métodos.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca por e-mail sem diferenciar maiúsculas/minúsculas (login e cadastro).
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // Evita cadastrar dois usuários com o mesmo e-mail.
    boolean existsByEmailIgnoreCase(String email);
}
