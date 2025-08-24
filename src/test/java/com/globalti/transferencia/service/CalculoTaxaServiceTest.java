package com.globalti.transferencia.service;

import com.globalti.transferencia.dto.CalculoTaxaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para o serviço de cálculo de taxas.
 * 
 * @author Erion Maia
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class CalculoTaxaServiceTest {

    @InjectMocks
    private CalculoTaxaService calculoTaxaService;

    private LocalDate hoje;

    @BeforeEach
    void setUp() {
        hoje = LocalDate.now();
    }

    @Test
    void testCalcularTaxa_0Dias() {
        // Arrange
        BigDecimal valor = new BigDecimal("1000.00");
        LocalDate dataTransferencia = hoje;

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertTrue(resultado.isSucesso());
        assertEquals(new BigDecimal("28.00"), resultado.getTaxa()); // R$ 3,00 + 2,5% de R$ 1000,00
        assertEquals(new BigDecimal("1028.00"), resultado.getValorTotal());
        assertEquals(0L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testCalcularTaxa_5Dias() {
        // Arrange
        BigDecimal valor = new BigDecimal("500.00");
        LocalDate dataTransferencia = hoje.plusDays(5);

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertTrue(resultado.isSucesso());
        assertEquals(new BigDecimal("12.00"), resultado.getTaxa()); // R$ 12,00 fixo
        assertEquals(new BigDecimal("512.00"), resultado.getValorTotal());
        assertEquals(5L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testCalcularTaxa_15Dias() {
        // Arrange
        BigDecimal valor = new BigDecimal("2000.00");
        LocalDate dataTransferencia = hoje.plusDays(15);

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertTrue(resultado.isSucesso());
        assertEquals(new BigDecimal("164.00"), resultado.getTaxa()); // 8,2% de R$ 2000,00
        assertEquals(new BigDecimal("2164.00"), resultado.getValorTotal());
        assertEquals(15L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testCalcularTaxa_25Dias() {
        // Arrange
        BigDecimal valor = new BigDecimal("1000.00");
        LocalDate dataTransferencia = hoje.plusDays(25);

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertTrue(resultado.isSucesso());
        assertEquals(new BigDecimal("69.00"), resultado.getTaxa()); // 6,9% de R$ 1000,00
        assertEquals(new BigDecimal("1069.00"), resultado.getValorTotal());
        assertEquals(25L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testCalcularTaxa_35Dias() {
        // Arrange
        BigDecimal valor = new BigDecimal("1500.00");
        LocalDate dataTransferencia = hoje.plusDays(35);

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertTrue(resultado.isSucesso());
        assertEquals(new BigDecimal("70.50"), resultado.getTaxa()); // 4,7% de R$ 1500,00
        assertEquals(new BigDecimal("1570.50"), resultado.getValorTotal());
        assertEquals(35L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testCalcularTaxa_45Dias() {
        // Arrange
        BigDecimal valor = new BigDecimal("300.00");
        LocalDate dataTransferencia = hoje.plusDays(45);

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertTrue(resultado.isSucesso());
        assertEquals(new BigDecimal("5.10"), resultado.getTaxa()); // 1,7% de R$ 300,00
        assertEquals(new BigDecimal("305.10"), resultado.getValorTotal());
        assertEquals(45L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testCalcularTaxa_60Dias_Falha() {
        // Arrange
        BigDecimal valor = new BigDecimal("1000.00");
        LocalDate dataTransferencia = hoje.plusDays(60);

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertFalse(resultado.isSucesso());
        assertEquals("Não há taxa aplicável para 60 dias", resultado.getMensagem());
        assertEquals(60L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testCalcularTaxa_DataPassado_Falha() {
        // Arrange
        BigDecimal valor = new BigDecimal("1000.00");
        LocalDate dataTransferencia = hoje.minusDays(1);

        // Act
        CalculoTaxaDTO resultado = calculoTaxaService.calcularTaxa(valor, dataTransferencia);

        // Assert
        assertFalse(resultado.isSucesso());
        assertEquals("A data de transferência não pode ser no passado", resultado.getMensagem());
        assertEquals(-1L, resultado.getDiasParaTransferencia());
    }

    @Test
    void testGetDescricaoRegraTaxa() {
        assertEquals("0 dias: R$ 3,00 + 2,5%", calculoTaxaService.getDescricaoRegraTaxa(0));
        assertEquals("1-10 dias: R$ 12,00 + 0,0%", calculoTaxaService.getDescricaoRegraTaxa(5));
        assertEquals("11-20 dias: R$ 0,00 + 8,2%", calculoTaxaService.getDescricaoRegraTaxa(15));
        assertEquals("21-30 dias: R$ 0,00 + 6,9%", calculoTaxaService.getDescricaoRegraTaxa(25));
        assertEquals("31-40 dias: R$ 0,00 + 4,7%", calculoTaxaService.getDescricaoRegraTaxa(35));
        assertEquals("41-50 dias: R$ 0,00 + 1,7%", calculoTaxaService.getDescricaoRegraTaxa(45));
        assertEquals("Mais de 50 dias: Taxa não aplicável", calculoTaxaService.getDescricaoRegraTaxa(60));
    }
}
