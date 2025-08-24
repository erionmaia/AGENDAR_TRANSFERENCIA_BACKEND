package com.globalti.transferencia.service;

import com.globalti.transferencia.dto.CalculoTaxaDTO;
import com.globalti.transferencia.dto.TransferenciaRequestDTO;
import com.globalti.transferencia.dto.TransferenciaResponseDTO;
import com.globalti.transferencia.entity.Transferencia;
import com.globalti.transferencia.entity.StatusTransferencia;
import com.globalti.transferencia.repository.TransferenciaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferenciaService {

    private final TransferenciaRepository transferenciaRepository;
    private final CalculoTaxaService calculoTaxaService;

    /**
     * Agenda uma nova transferência financeira.
     * 
     * @param requestDTO dados da transferência
     * @return DTO com os dados da transferência agendada
     * @throws IllegalArgumentException se não for possível calcular a taxa
     */
    @Transactional
    public TransferenciaResponseDTO agendarTransferencia(TransferenciaRequestDTO requestDTO) {
        log.info("Agendando transferência: {}", requestDTO);
        
        // Calcula a taxa
        CalculoTaxaDTO calculoTaxa = calculoTaxaService.calcularTaxa(
            requestDTO.getValor(), 
            requestDTO.getDataTransferencia()
        );
        
        if (!calculoTaxa.isSucesso()) {
            throw new IllegalArgumentException(calculoTaxa.getMensagem());
        }
        
        // Cria a entidade de transferência
        Transferencia transferencia = new Transferencia();
        transferencia.setContaOrigem(requestDTO.getContaOrigem());
        transferencia.setContaDestino(requestDTO.getContaDestino());
        transferencia.setValor(requestDTO.getValor());
        transferencia.setTaxa(calculoTaxa.getTaxa());
        transferencia.setDataTransferencia(requestDTO.getDataTransferencia());
        transferencia.setStatus(StatusTransferencia.AGENDADA);
        
        // Salva no banco
        Transferencia transferenciaSalva = transferenciaRepository.save(transferencia);
        
        log.info("Transferência agendada com sucesso. ID: {}", transferenciaSalva.getId());
        
        return converterParaResponseDTO(transferenciaSalva);
    }

    /**
     * Busca todas as transferências cadastradas.
     * 
     * @return lista de transferências
     */
    public List<TransferenciaResponseDTO> listarTodasTransferencias() {
        log.info("Buscando todas as transferências");
        
        List<Transferencia> transferencias = transferenciaRepository.findAll();
        
        return transferencias.stream()
            .map(this::converterParaResponseDTO)
            .sorted((t1, t2) -> t2.getDataCriacao().compareTo(t1.getDataCriacao()))
            .collect(Collectors.toList());
    }

    /**
     * Busca uma transferência por ID.
     * 
     * @param id ID da transferência
     * @return DTO da transferência
     * @throws EntityNotFoundException se não encontrada
     */
    public TransferenciaResponseDTO buscarTransferenciaPorId(Long id) {
        log.info("Buscando transferência com ID: {}", id);
        
        Transferencia transferencia = transferenciaRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Transferência não encontrada com ID: " + id));
        
        return converterParaResponseDTO(transferencia);
    }

    /**
     * Busca transferências por conta de origem.
     * 
     * @param contaOrigem conta de origem
     * @return lista de transferências
     */
    public List<TransferenciaResponseDTO> buscarPorContaOrigem(String contaOrigem) {
        log.info("Buscando transferências da conta de origem: {}", contaOrigem);
        
        List<Transferencia> transferencias = transferenciaRepository.findByContaOrigemOrderByDataCriacaoDesc(contaOrigem);
        
        return transferencias.stream()
            .map(this::converterParaResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Busca transferências por conta de destino.
     * 
     * @param contaDestino conta de destino
     * @return lista de transferências
     */
    public List<TransferenciaResponseDTO> buscarPorContaDestino(String contaDestino) {
        log.info("Buscando transferências para a conta de destino: {}", contaDestino);
        
        List<Transferencia> transferencias = transferenciaRepository.findByContaDestinoOrderByDataCriacaoDesc(contaDestino);
        
        return transferencias.stream()
            .map(this::converterParaResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Busca transferências por período de data de transferência.
     * 
     * @param dataInicio data de início
     * @param dataFim data de fim
     * @return lista de transferências
     */
    public List<TransferenciaResponseDTO> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        log.info("Buscando transferências no período: {} a {}", dataInicio, dataFim);
        
        List<Transferencia> transferencias = transferenciaRepository
            .findByDataTransferenciaBetweenOrderByDataCriacaoDesc(dataInicio, dataFim);
        
        return transferencias.stream()
            .map(this::converterParaResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Cancela uma transferência agendada.
     * 
     * @param id ID da transferência
     * @return DTO da transferência cancelada
     * @throws EntityNotFoundException se não encontrada
     * @throws IllegalStateException se não puder ser cancelada
     */
    @Transactional
    public TransferenciaResponseDTO cancelarTransferencia(Long id) {
        log.info("Cancelando transferência com ID: {}", id);
        
        Transferencia transferencia = transferenciaRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Transferência não encontrada com ID: " + id));
        
        if (transferencia.getStatus() != StatusTransferencia.AGENDADA) {
            throw new IllegalStateException("Apenas transferências agendadas podem ser canceladas");
        }
        
        transferencia.setStatus(StatusTransferencia.CANCELADA);
        Transferencia transferenciaCancelada = transferenciaRepository.save(transferencia);
        
        log.info("Transferência cancelada com sucesso. ID: {}", id);
        
        return converterParaResponseDTO(transferenciaCancelada);
    }

    /**
     * Converte uma entidade Transferencia para TransferenciaResponseDTO.
     * 
     * @param transferencia entidade a ser convertida
     * @return DTO de resposta
     */
    private TransferenciaResponseDTO converterParaResponseDTO(Transferencia transferencia) {
        TransferenciaResponseDTO responseDTO = new TransferenciaResponseDTO();
        responseDTO.setId(transferencia.getId());
        responseDTO.setContaOrigem(transferencia.getContaOrigem());
        responseDTO.setContaDestino(transferencia.getContaDestino());
        responseDTO.setValor(transferencia.getValor());
        responseDTO.setTaxa(transferencia.getTaxa());
        responseDTO.setValorTotal(transferencia.getValorTotal());
        responseDTO.setDataTransferencia(transferencia.getDataTransferencia());
        responseDTO.setDataAgendamento(transferencia.getDataAgendamento());
        responseDTO.setDataCriacao(transferencia.getDataCriacao());
        responseDTO.setStatus(transferencia.getStatus());
        responseDTO.setDiasParaTransferencia(transferencia.getDiasParaTransferencia());
        
        return responseDTO;
    }
}
