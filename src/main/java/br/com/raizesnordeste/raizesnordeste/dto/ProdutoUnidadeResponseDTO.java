package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.ProdutoUnidade;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record ProdutoUnidadeResponseDTO(

        // identificador único do registro
        @Schema(example = "1")
        Long id,
        @Schema(example = "1")
        Long produtoId,
        String produtoNome,
        @Schema(example = "1")
        Long unidadeId,
        String unidadeNome,
        // preço monetário com precisão decimal
        @Schema(example = "12.50")
        BigDecimal preco,
        // quantidade disponível no estoque da unidade
        @Schema(example = "50")
        Integer estoque,
        // indica se o produto está disponível no cardápio
        @Schema(example = "true")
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
