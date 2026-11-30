package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.ProdutoUnidade;

import java.math.BigDecimal;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record ProdutoUnidadeResponseDTO(

        // identificador único do registro
        Long id,
        Long produtoId,
        String produtoNome,
        Long unidadeId,
        String unidadeNome,
        // preço monetário com precisão decimal
        BigDecimal preco,
        // quantidade disponível no estoque da unidade
        Integer estoque,
        // indica se o produto está disponível no cardápio
        Boolean disponivel

) {

    // converte a entidade persistida em um DTO, definindo os campos expostos pela API
    public static ProdutoUnidadeResponseDTO fromEntity(
            ProdutoUnidade produtoUnidade
    ) {

        return new ProdutoUnidadeResponseDTO(
                produtoUnidade.getId(),
                produtoUnidade.getProduto().getId(),
                produtoUnidade.getProduto().getNome(),
                produtoUnidade.getUnidade().getId(),
                produtoUnidade.getUnidade().getNome(),
                produtoUnidade.getPreco(),
                produtoUnidade.getEstoque(),
                produtoUnidade.getDisponivel()
        );
    }
}