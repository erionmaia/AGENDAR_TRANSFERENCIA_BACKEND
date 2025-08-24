package com.globalti.transferencia.controller;

import com.globalti.transferencia.dto.LoginRequestDTO;
import com.globalti.transferencia.dto.LoginResponseDTO;
import com.globalti.transferencia.entity.Usuario;
import com.globalti.transferencia.repository.UsuarioRepository;
import com.globalti.transferencia.security.JwtTokenProvider;
import com.globalti.transferencia.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    /**
     * Endpoint para autenticação de usuários.
     * 
     * @param loginRequest dados de login
     * @return resposta com token JWT
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(),
                loginRequest.getPassword()
            )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        
        LoginResponseDTO response = new LoginResponseDTO();
        response.setToken(jwt);
        response.setTipo("Bearer");
        
        // Verifica se é UserPrincipal ou o tipo padrão do Spring Security
        if (authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            response.setId(userPrincipal.getId());
            response.setUsername(userPrincipal.getUsername());
            response.setEmail(userPrincipal.getEmail());
            response.setNomeCompleto(userPrincipal.getNomeCompleto());
        } else {
            // Fallback para o tipo padrão
            response.setId(null);
            response.setUsername(authentication.getName());
            response.setEmail(null);
            response.setNomeCompleto(null);
        }
        
        response.setRoles(authentication.getAuthorities().stream()
            .map(auth -> auth.getAuthority())
            .collect(java.util.stream.Collectors.toSet()));
        response.setMensagem("Login realizado com sucesso");
        response.setSucesso(true);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para registro de novos usuários.
     * 
     * @param usuario dados do usuário
     * @return usuário criado
     */
    @PostMapping("/registro")
    public ResponseEntity<Usuario> registro(@Valid @RequestBody Usuario usuario) {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            return ResponseEntity.badRequest().build();
        }

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            return ResponseEntity.badRequest().build();
        }

        // Criptografa a senha
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        
        // Define roles padrão
        Set<String> roles = new HashSet<>();
        roles.add("ROLE_USER");
        usuario.setRoles(roles);
        
        // Define como ativo
        usuario.setAtivo(true);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        usuarioSalvo.setPassword(null); // Remove a senha da resposta
        
        return ResponseEntity.ok(usuarioSalvo);
    }

    /**
     * Endpoint para verificar se o token é válido.
     * 
     * @return status da validação
     */
    @GetMapping("/validar")
    public ResponseEntity<String> validarToken() {
        return ResponseEntity.ok("Token válido");
    }

    /**
     * Endpoint de teste para verificar se o CORS e JSON estão funcionando.
     * 
     * @param loginRequest dados de teste
     * @return dados recebidos
     */
    @PostMapping("/teste")
    public ResponseEntity<Map<String, Object>> teste(@RequestBody LoginRequestDTO loginRequest) {
        Map<String, Object> response = new HashMap<>();
        response.put("username", loginRequest.getUsername());
        response.put("password", loginRequest.getPassword());
        response.put("usernameNull", loginRequest.getUsername() == null);
        response.put("passwordNull", loginRequest.getPassword() == null);
        response.put("message", "Dados recebidos com sucesso");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de teste simples para verificar se o JSON está sendo recebido.
     * 
     * @return dados de teste
     */
    @PostMapping("/teste-simples")
    public ResponseEntity<Map<String, Object>> testeSimples(@RequestBody Map<String, Object> dados) {
        Map<String, Object> response = new HashMap<>();
        response.put("dadosRecebidos", dados);
        response.put("message", "JSON recebido com sucesso");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
}
