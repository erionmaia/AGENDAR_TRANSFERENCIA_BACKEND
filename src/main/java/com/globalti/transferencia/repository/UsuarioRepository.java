package com.globalti.transferencia.repository;

import com.globalti.transferencia.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA para operações de banco de dados com usuários.
 * 
 * @author Erion Maia
 * @version 1.0.0
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca usuário por nome de usuário.
     * 
     * @param username nome de usuário
     * @return usuário encontrado
     */
    Optional<Usuario> findByUsername(String username);

    /**
     * Busca usuário por email.
     * 
     * @param email email do usuário
     * @return usuário encontrado
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Verifica se existe usuário com o nome de usuário.
     * 
     * @param username nome de usuário
     * @return true se existir
     */
    boolean existsByUsername(String username);

    /**
     * Verifica se existe usuário com o email.
     * 
     * @param email email do usuário
     * @return true se existir
     */
    boolean existsByEmail(String email);

    /**
     * Busca usuários ativos.
     * 
     * @return lista de usuários ativos
     */
    List<Usuario> findByAtivoTrue();
}
