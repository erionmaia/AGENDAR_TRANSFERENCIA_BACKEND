package com.globalti.transferencia.service;

import com.globalti.transferencia.dto.CalculoTaxaDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class CalculoTaxaService {

    /**
     * Calcula a taxa de transferência baseada no valor e na data de transferência.
     * 
     * @param valor valor da transferência
     * @param dataTransferencia data em que será realizada a transferência
     * @return DTO com o cálculo da taxa
     */
    public CalculoTaxaDTO calcularTaxa(BigDecimal valor, LocalDate dataTransferencia) {
        LocalDate hoje = LocalDate.now();
        long diasParaTransferencia = ChronoUnit.DAYS.between(hoje, dataTransferencia);
        
        if (diasParaTransferencia < 0) {
            return new CalculoTaxaDTO(
                valor, dataTransferencia, diasParaTransferencia,
                BigDecimal.ZERO, valor,
                "A data de transferência não pode ser no passado", false
            );
        }

        BigDecimal taxa = calcularTaxaPorDias(diasParaTransferencia, valor);
        
        if (taxa == null) {
            return new CalculoTaxaDTO(
                valor, dataTransferencia, diasParaTransferencia,
                BigDecimal.ZERO, valor,
                "Não há taxa aplicável para " + diasParaTransferencia + " dias", false
            );
        }

        BigDecimal valorTotal = valor.add(taxa);
        
        return new CalculoTaxaDTO(
            valor, dataTransferencia, diasParaTransferencia,
            taxa, valorTotal,
            "Taxa calculada com sucesso", true
        );
    }

    /**
     * Calcula a taxa baseada no número de dias para transferência.
     * 
     * @param diasParaTransferencia número de dias para a transferência
     * @param valor valor da transferência
     * @return taxa calculada ou null se não aplicável
     */
    private BigDecimal calcularTaxaPorDias(long diasParaTransferencia, BigDecimal valor) {
        BigDecimal taxa;
        
        if (diasParaTransferencia == 0) {
            // 0 dias: R$ 3,00 + 2,5%
            taxa = new BigDecimal("3.00").add(
                valor.multiply(new BigDecimal("0.025"))
            );
        } else if (diasParaTransferencia >= 1 && diasParaTransferencia <= 10) {
            // 1-10 dias: R$ 12,00 + 0,0%
            taxa = new BigDecimal("12.00");
        } else if (diasParaTransferencia >= 11 && diasParaTransferencia <= 20) {
            // 11-20 dias: R$ 0,00 + 8,2%
            taxa = valor.multiply(new BigDecimal("0.082"));
        } else if (diasParaTransferencia >= 21 && diasParaTransferencia <= 30) {
            // 21-30 dias: R$ 0,00 + 6,9%
            taxa = valor.multiply(new BigDecimal("0.069"));
        } else if (diasParaTransferencia >= 31 && diasParaTransferencia <= 40) {
            // 31-40 dias: R$ 0,00 + 4,7%
            taxa = valor.multiply(new BigDecimal("0.047"));
        } else if (diasParaTransferencia >= 41 && diasParaTransferencia <= 50) {
            // 41-50 dias: R$ 0,00 + 1,7%
            taxa = valor.multiply(new BigDecimal("0.017"));
        } else {
            // Mais de 50 dias: não há taxa aplicável
            return null;
        }
        
        // Arredonda para 2 casas decimais
        return taxa.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Obtém a descrição da regra de taxa aplicável.
     * 
     * @param diasParaTransferencia número de dias para a transferência
     * @return descrição da regra
     */
    public String getDescricaoRegraTaxa(long diasParaTransferencia) {
        if (diasParaTransferencia == 0) {
            return "0 dias: R$ 3,00 + 2,5%";
        } else if (diasParaTransferencia >= 1 && diasParaTransferencia <= 10) {
            return "1-10 dias: R$ 12,00 + 0,0%";
        } else if (diasParaTransferencia >= 11 && diasParaTransferencia <= 20) {
            return "11-20 dias: R$ 0,00 + 8,2%";
        } else if (diasParaTransferencia >= 21 && diasParaTransferencia <= 30) {
            return "21-30 dias: R$ 0,00 + 6,9%";
        } else if (diasParaTransferencia >= 31 && diasParaTransferencia <= 40) {
            return "31-40 dias: R$ 0,00 + 4,7%";
        } else if (diasParaTransferencia >= 41 && diasParaTransferencia <= 50) {
            return "41-50 dias: R$ 0,00 + 1,7%";
        } else {
            return "Mais de 50 dias: Taxa não aplicável";
        }
    }
}
