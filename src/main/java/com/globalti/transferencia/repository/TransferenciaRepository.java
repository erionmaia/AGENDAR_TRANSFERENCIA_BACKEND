package com.globalti.transferencia.repository;

import com.globalti.transferencia.entity.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {

    /**
     * Busca transferências por conta de origem.
     * 
     * @param contaOrigem conta de origem
     * @return lista de transferências
     */
    List<Transferencia> findByContaOrigemOrderByDataCriacaoDesc(String contaOrigem);

    /**
     * Busca transferências por conta de destino.
     * 
     * @param contaDestino conta de destino
     * @return lista de transferências
     */
    List<Transferencia> findByContaDestinoOrderByDataCriacaoDesc(String contaDestino);

    /**
     * Busca transferências por data de transferência.
     * 
     * @param dataTransferencia data de transferência
     * @return lista de transferências
     */
    List<Transferencia> findByDataTransferenciaOrderByDataCriacaoDesc(LocalDate dataTransferencia);

    /**
     * Busca transferências por período de data de transferência.
     * 
     * @param dataInicio data de início
     * @param dataFim data de fim
     * @return lista de transferências
     */
    @Query("SELECT t FROM Transferencia t WHERE t.dataTransferencia BETWEEN :dataInicio AND :dataFim ORDER BY t.dataCriacao DESC")
    List<Transferencia> findByDataTransferenciaBetweenOrderByDataCriacaoDesc(
        @Param("dataInicio") LocalDate dataInicio, 
        @Param("dataFim") LocalDate dataFim
    );

    /**
     * Busca transferências por status.
     * 
     * @param status status da transferência
     * @return lista de transferências
     */
    List<Transferencia> findByStatusOrderByDataCriacaoDesc(String status);

    /**
     * Busca transferências agendadas para uma data específica.
     * 
     * @param dataTransferencia data de transferência
     * @return lista de transferências
     */
    @Query("SELECT t FROM Transferencia t WHERE t.dataTransferencia = :dataTransferencia AND t.status = 'AGENDADA' ORDER BY t.dataCriacao ASC")
    List<Transferencia> findAgendadasParaData(@Param("dataTransferencia") LocalDate dataTransferencia);

    /**
     * Conta o número de transferências por conta de origem.
     * 
     * @param contaOrigem conta de origem
     * @return número de transferências
     */
    long countByContaOrigem(String contaOrigem);

    /**
     * Conta o número de transferências por conta de destino.
     * 
     * @param contaDestino conta de destino
     * @return número de transferências
     */
    long countByContaDestino(String contaDestino);
}
