package com.globalti.transferencia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO para respostas de login.
 * 
 * @author Erion Maia
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private String token;
    private String tipo = "Bearer";
    private Long id;
    private String username;
    private String email;
    private String nomeCompleto;
    private Set<String> roles;
    private String mensagem;
    private boolean sucesso;
}
