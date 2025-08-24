package com.globalti.transferencia.controller;

import com.globalti.transferencia.dto.CalculoTaxaDTO;
import com.globalti.transferencia.dto.TransferenciaRequestDTO;
import com.globalti.transferencia.dto.TransferenciaResponseDTO;
import com.globalti.transferencia.service.CalculoTaxaService;
import com.globalti.transferencia.service.TransferenciaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transferencias")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TransferenciaController {

    private final TransferenciaService transferenciaService;
    private final CalculoTaxaService calculoTaxaService;

    /**
     * Agenda uma nova transferência financeira.
     * 
     * @param requestDTO dados da transferência
     * @return transferência agendada
     */
    @PostMapping
    public ResponseEntity<TransferenciaResponseDTO> agendarTransferencia(
            @Valid @RequestBody TransferenciaRequestDTO requestDTO) {
        log.info("Recebida requisição para agendar transferência: {}", requestDTO);
        
        try {
            TransferenciaResponseDTO transferencia = transferenciaService.agendarTransferencia(requestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(transferencia);
        } catch (IllegalArgumentException e) {
            log.error("Erro ao agendar transferência: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Lista todas as transferências cadastradas.
     * 
     * @return lista de transferências
     */
    @GetMapping
    public ResponseEntity<List<TransferenciaResponseDTO>> listarTodasTransferencias() {
        log.info("Recebida requisição para listar todas as transferências");
        
        List<TransferenciaResponseDTO> transferencias = transferenciaService.listarTodasTransferencias();
        return ResponseEntity.ok(transferencias);
    }

    /**
     * Busca uma transferência por ID.
     * 
     * @param id ID da transferência
     * @return transferência encontrada
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransferenciaResponseDTO> buscarTransferenciaPorId(@PathVariable Long id) {
        log.info("Recebida requisição para buscar transferência com ID: {}", id);
        
        TransferenciaResponseDTO transferencia = transferenciaService.buscarTransferenciaPorId(id);
        return ResponseEntity.ok(transferencia);
    }

    /**
     * Busca transferências por conta de origem.
     * 
     * @param contaOrigem conta de origem
     * @return lista de transferências
     */
    @GetMapping("/origem/{contaOrigem}")
    public ResponseEntity<List<TransferenciaResponseDTO>> buscarPorContaOrigem(
            @PathVariable String contaOrigem) {
        log.info("Recebida requisição para buscar transferências da conta de origem: {}", contaOrigem);
        
        List<TransferenciaResponseDTO> transferencias = transferenciaService.buscarPorContaOrigem(contaOrigem);
        return ResponseEntity.ok(transferencias);
    }

    /**
     * Busca transferências por conta de destino.
     * 
     * @param contaDestino conta de destino
     * @return lista de transferências
     */
    @GetMapping("/destino/{contaDestino}")
    public ResponseEntity<List<TransferenciaResponseDTO>> buscarPorContaDestino(
            @PathVariable String contaDestino) {
        log.info("Recebida requisição para buscar transferências para a conta de destino: {}", contaDestino);
        
        List<TransferenciaResponseDTO> transferencias = transferenciaService.buscarPorContaDestino(contaDestino);
        return ResponseEntity.ok(transferencias);
    }

    /**
     * Busca transferências por período de data de transferência.
     * 
     * @param dataInicio data de início (formato: yyyy-MM-dd)
     * @param dataFim data de fim (formato: yyyy-MM-dd)
     * @return lista de transferências
     */
    @GetMapping("/periodo")
    public ResponseEntity<List<TransferenciaResponseDTO>> buscarPorPeriodo(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataFim) {
        log.info("Recebida requisição para buscar transferências no período: {} a {}", dataInicio, dataFim);
        
        List<TransferenciaResponseDTO> transferencias = transferenciaService.buscarPorPeriodo(dataInicio, dataFim);
        return ResponseEntity.ok(transferencias);
    }

    /**
     * Cancela uma transferência agendada.
     * 
     * @param id ID da transferência
     * @return transferência cancelada
     */
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<TransferenciaResponseDTO> cancelarTransferencia(@PathVariable Long id) {
        log.info("Recebida requisição para cancelar transferência com ID: {}", id);
        
        TransferenciaResponseDTO transferencia = transferenciaService.cancelarTransferencia(id);
        return ResponseEntity.ok(transferencia);
    }

    /**
     * Calcula a taxa para uma transferência sem salvá-la.
     * 
     * @param valor valor da transferência
     * @param dataTransferencia data de transferência (formato: yyyy-MM-dd)
     * @return cálculo da taxa
     */
    @GetMapping("/calcular-taxa")
    public ResponseEntity<CalculoTaxaDTO> calcularTaxa(
            @RequestParam BigDecimal valor,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataTransferencia) {
        log.info("Recebida requisição para calcular taxa: valor={}, data={}", valor, dataTransferencia);
        
        CalculoTaxaDTO calculoTaxa = calculoTaxaService.calcularTaxa(valor, dataTransferencia);
        return ResponseEntity.ok(calculoTaxa);
    }

    /**
     * Endpoint de health check.
     * 
     * @return status da aplicação
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Sistema de Transferências Financeiras funcionando normalmente!");
    }
}
