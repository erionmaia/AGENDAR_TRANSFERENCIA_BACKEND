package com.globalti.transferencia.dto;

import com.globalti.transferencia.entity.StatusTransferencia;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaResponseDTO {

    private Long id;
    private String contaOrigem;
    private String contaDestino;
    private BigDecimal valor;
    private BigDecimal taxa;
    private BigDecimal valorTotal;
    private LocalDate dataTransferencia;
    private LocalDate dataAgendamento;
    private LocalDateTime dataCriacao;
    private StatusTransferencia status;
    private Long diasParaTransferencia;
}
