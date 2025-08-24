package com.globalti.transferencia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TransferenciaApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransferenciaApplication.class, args);
        System.out.println("🚀 Sistema de Transferências Financeiras iniciado com sucesso!");
        System.out.println("📊 API disponível em: http://localhost:8080/");
        System.out.println("🗄️  Console H2 disponível em: http://localhost:8080/h2-console");
    }
}
