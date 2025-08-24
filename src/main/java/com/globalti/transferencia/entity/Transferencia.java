package com.globalti.transferencia.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transferencias")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A conta de origem é obrigatória")
    @Pattern(regexp = "^[0-9]{10}$", message = "A conta de origem deve ter exatamente 10 dígitos")
    @Column(name = "conta_origem", nullable = false, length = 10)
    private String contaOrigem;

    @NotBlank(message = "A conta de destino é obrigatória")
    @Pattern(regexp = "^[0-9]{10}$", message = "A conta de destino deve ter exatamente 10 dígitos")
    @Column(name = "conta_destino", nullable = false, length = 10)
    private String contaDestino;

    @NotNull(message = "O valor da transferência é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "O valor deve ter no máximo 10 dígitos inteiros e 2 decimais")
    @Column(name = "valor", nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @NotNull(message = "A taxa é obrigatória")
    @DecimalMin(value = "0.00", message = "A taxa não pode ser negativa")
    @Digits(integer = 3, fraction = 2, message = "A taxa deve ter no máximo 3 dígitos inteiros e 2 decimais")
    @Column(name = "taxa", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxa;

    @NotNull(message = "A data de transferência é obrigatória")
    @Column(name = "data_transferencia", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataTransferencia;

    @NotNull(message = "A data de agendamento é obrigatória")
    @Column(name = "data_agendamento", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataAgendamento;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StatusTransferencia status;

    @PrePersist
    protected void onCreate() {
        this.dataCriacao = LocalDateTime.now();
        this.dataAgendamento = LocalDate.now();
        if (this.status == null) {
            this.status = StatusTransferencia.AGENDADA;
        }
    }

    /**
     * Calcula o valor total da transferência (valor + taxa)
     * @return valor total
     */
    public BigDecimal getValorTotal() {
        return this.valor.add(this.taxa);
    }

    /**
     * Calcula o número de dias entre a data de agendamento e a data de transferência
     * @return número de dias
     */
    public long getDiasParaTransferencia() {
        return this.dataAgendamento.until(this.dataTransferencia).getDays();
    }

    @AssertTrue(message = "A data de transferência deve ser hoje ou uma data futura")
    public boolean isDataTransferenciaValida() {
        if (dataTransferencia == null) {
            return false;
        }
        LocalDate hoje = LocalDate.now();
        return !dataTransferencia.isBefore(hoje);
    }
}
