package br.com.raizesnordeste.raizesnordeste.enums;

// define os tipos de movimentação reconhecidos pelo domínio; a camada de serviço determina quais operações são permitidas
public enum TipoMovimentacaoEstoque {

    // representa entrada de itens no estoque
    ENTRADA,
    // representa saída de itens do estoque
    SAIDA,
    // representa ajuste de estoque; sua execução depende das regras do serviço
    AJUSTE

}