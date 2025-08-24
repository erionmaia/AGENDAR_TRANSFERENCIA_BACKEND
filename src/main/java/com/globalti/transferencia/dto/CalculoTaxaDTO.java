package com.globalti.transferencia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculoTaxaDTO {

    private BigDecimal valor;
    private LocalDate dataTransferencia;
    private Long diasParaTransferencia;
    private BigDecimal taxa;
    private BigDecimal valorTotal;
    private String mensagem;
    private boolean sucesso;
}
