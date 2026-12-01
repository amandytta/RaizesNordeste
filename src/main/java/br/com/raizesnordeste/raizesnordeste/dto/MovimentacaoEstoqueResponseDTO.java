package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.MovimentacaoEstoque;
import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoEstoque;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record MovimentacaoEstoqueResponseDTO(

        // identificador único do registro
        @Schema(example = "1")
        Long id,
        @Schema(example = "1")
        Long produtoUnidadeId,
        @Schema(example = "1")
        Long produtoId,
        String produtoNome,
        @Schema(example = "1")
        Long unidadeId,
        String unidadeNome,
        // identificador do pedido associado, quando houver
        @Schema(example = "1")
        Long pedidoId,
        // identificador do usuário associado
        @Schema(example = "1")
        Long usuarioId,
        // tipo de movimentação de estoque
        @Schema(example = "ENTRADA")
        TipoMovimentacaoEstoque tipo,
        // quantidade de itens movimentados
        @Schema(example = "2")
        Integer quantidade,
        // saldo de estoque antes da movimentação
        Integer estoqueAnterior,
        // saldo de estoque após a movimentação
        Integer estoquePosterior,
        // justificativa da movimentação
        @Schema(example = "Recebimento de mercadoria")
        String motivo,
        // data e hora da movimentação
        LocalDateTime dataMovimentacao

) {

    // converte a entidade persistida em um DTO, definindo os campos expostos pela API
    public static MovimentacaoEstoqueResponseDTO fromEntity(
            MovimentacaoEstoque movimentacao
    ) {

        return new MovimentacaoEstoqueResponseDTO(
                movimentacao.getId(),
                movimentacao.getProdutoUnidade().getId(),
                movimentacao.getProdutoUnidade().getProduto().getId(),
                movimentacao.getProdutoUnidade().getProduto().getNome(),
                movimentacao.getProdutoUnidade().getUnidade().getId(),
                movimentacao.getProdutoUnidade().getUnidade().getNome(),
                movimentacao.getPedidoId(),
                movimentacao.getUsuario() != null
                        ? movimentacao.getUsuario().getId()
                        : null,
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                movimentacao.getEstoqueAnterior(),
                movimentacao.getEstoquePosterior(),
                movimentacao.getMotivo(),
                movimentacao.getDataMovimentacao()
        );
    }
}
