package com.globalti.transferencia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaRequestDTO {

    @NotBlank(message = "A conta de origem é obrigatória")
    @Pattern(regexp = "^[0-9]{10}$", message = "A conta de origem deve ter exatamente 10 dígitos")
    private String contaOrigem;

    @NotBlank(message = "A conta de destino é obrigatória")
    @Pattern(regexp = "^[0-9]{10}$", message = "A conta de destino deve ter exatamente 10 dígitos")
    private String contaDestino;

    @NotNull(message = "O valor da transferência é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "O valor deve ter no máximo 10 dígitos inteiros e 2 decimais")
    private BigDecimal valor;

    @NotNull(message = "A data de transferência é obrigatória")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataTransferencia;

    /**
     * Validação customizada para permitir datas a partir de hoje (incluindo hoje)
     */
    @AssertTrue(message = "A data de transferência deve ser hoje ou uma data futura")
    public boolean isDataTransferenciaValida() {
        if (dataTransferencia == null) {
            return false;
        }
        LocalDate hoje = LocalDate.now();
        return !dataTransferencia.isBefore(hoje);
    }
}
