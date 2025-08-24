package com.globalti.transferencia.config;

import com.globalti.transferencia.entity.Transferencia;
import com.globalti.transferencia.entity.Usuario;
import com.globalti.transferencia.entity.StatusTransferencia;
import com.globalti.transferencia.repository.TransferenciaRepository;
import com.globalti.transferencia.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer {

    @Autowired
    private TransferenciaRepository transferenciaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void initializeData() {
        // Só inicializa se não houver dados
        if (usuarioRepository.count() == 0) {
            initializeUsers();
        }
        
        if (transferenciaRepository.count() == 0) {
            initializeTransferencias();
        }
    }

    private void initializeUsers() {
        // Usuário Erion Maia (Admin)
        Usuario erion = new Usuario();
        erion.setUsername("erionmaia");
        erion.setEmail("erionmaia@gmail.com");
        erion.setPassword(passwordEncoder.encode("admin123"));
        erion.setNomeCompleto("Erion Maia");
        erion.setAtivo(true);
        erion.setDataCriacao(LocalDateTime.now());
        erion.setUltimoAcesso(LocalDateTime.now());
        
        Set<String> erionRoles = new HashSet<>();
        erionRoles.add("ROLE_ADMIN");
        erionRoles.add("ROLE_USER");
        erion.setRoles(erionRoles);
        
        usuarioRepository.save(erion);

        // Usuário Admin
        Usuario admin = new Usuario();
        admin.setUsername("admin");
        admin.setEmail("admin@globalti.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setNomeCompleto("Administrador do Sistema");
        admin.setAtivo(true);
        admin.setDataCriacao(LocalDateTime.now());
        admin.setUltimoAcesso(LocalDateTime.now());
        
        Set<String> adminRoles = new HashSet<>();
        adminRoles.add("ROLE_ADMIN");
        adminRoles.add("ROLE_USER");
        admin.setRoles(adminRoles);
        
        usuarioRepository.save(admin);

        // Usuário Padrão
        Usuario user = new Usuario();
        user.setUsername("user");
        user.setEmail("user@globalti.com");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setNomeCompleto("Usuário Padrão");
        user.setAtivo(true);
        user.setDataCriacao(LocalDateTime.now());
        user.setUltimoAcesso(LocalDateTime.now());
        
        Set<String> userRoles = new HashSet<>();
        userRoles.add("ROLE_USER");
        user.setRoles(userRoles);
        
        usuarioRepository.save(user);
    }

    private void initializeTransferencias() {
        LocalDate hoje = LocalDate.now();
        LocalDateTime agora = LocalDateTime.now();

        // Transferência 1
        Transferencia t1 = new Transferencia();
        t1.setContaOrigem("1234567890");
        t1.setContaDestino("0987654321");
        t1.setValor(new BigDecimal("1000.00"));
        t1.setTaxa(new BigDecimal("28.00"));
        t1.setDataTransferencia(hoje);
        t1.setDataAgendamento(hoje);
        t1.setDataCriacao(agora);
        t1.setStatus(StatusTransferencia.AGENDADA);
        transferenciaRepository.save(t1);

        // Transferência 2
        Transferencia t2 = new Transferencia();
        t2.setContaOrigem("1111111111");
        t2.setContaDestino("2222222222");
        t2.setValor(new BigDecimal("500.00"));
        t2.setTaxa(new BigDecimal("12.00"));
        t2.setDataTransferencia(hoje.plusDays(5));
        t2.setDataAgendamento(hoje);
        t2.setDataCriacao(agora);
        t2.setStatus(StatusTransferencia.AGENDADA);
        transferenciaRepository.save(t2);

        // Transferência 3
        Transferencia t3 = new Transferencia();
        t3.setContaOrigem("3333333333");
        t3.setContaDestino("4444444444");
        t3.setValor(new BigDecimal("2000.00"));
        t3.setTaxa(new BigDecimal("164.00"));
        t3.setDataTransferencia(hoje.plusDays(15));
        t3.setDataAgendamento(hoje);
        t3.setDataCriacao(agora);
        t3.setStatus(StatusTransferencia.AGENDADA);
        transferenciaRepository.save(t3);

        // Transferência 4
        Transferencia t4 = new Transferencia();
        t4.setContaOrigem("5555555555");
        t4.setContaDestino("6666666666");
        t4.setValor(new BigDecimal("750.00"));
        t4.setTaxa(new BigDecimal("51.75"));
        t4.setDataTransferencia(hoje.plusDays(25));
        t4.setDataAgendamento(hoje);
        t4.setDataCriacao(agora);
        t4.setStatus(StatusTransferencia.AGENDADA);
        transferenciaRepository.save(t4);

        // Transferência 5
        Transferencia t5 = new Transferencia();
        t5.setContaOrigem("7777777777");
        t5.setContaDestino("8888888888");
        t5.setValor(new BigDecimal("1500.00"));
        t5.setTaxa(new BigDecimal("70.50"));
        t5.setDataTransferencia(hoje.plusDays(35));
        t5.setDataAgendamento(hoje);
        t5.setDataCriacao(agora);
        t5.setStatus(StatusTransferencia.AGENDADA);
        transferenciaRepository.save(t5);

        // Transferência 6
        Transferencia t6 = new Transferencia();
        t6.setContaOrigem("9999999999");
        t6.setContaDestino("0000000000");
        t6.setValor(new BigDecimal("300.00"));
        t6.setTaxa(new BigDecimal("5.10"));
        t6.setDataTransferencia(hoje.plusDays(45));
        t6.setDataAgendamento(hoje);
        t6.setDataCriacao(agora);
        t6.setStatus(StatusTransferencia.AGENDADA);
        transferenciaRepository.save(t6);
    }
}
