package com.globalti.transferencia.entity;

public enum StatusTransferencia {
    
    /**
     * Transferência agendada e aguardando execução
     */
    AGENDADA("Agendada"),
    
    /**
     * Transferência em processamento
     */
    PROCESSANDO("Processando"),
    
    /**
     * Transferência realizada com sucesso
     */
    REALIZADA("Realizada"),
    
    /**
     * Transferência cancelada
     */
    CANCELADA("Cancelada"),
    
    /**
     * Transferência com erro
     */
    ERRO("Erro");

    private final String descricao;

    StatusTransferencia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return this.descricao;
    }
}
