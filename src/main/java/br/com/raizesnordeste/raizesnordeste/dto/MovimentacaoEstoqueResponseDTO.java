package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.MovimentacaoEstoque;
import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoEstoque;

import java.time.LocalDateTime;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record MovimentacaoEstoqueResponseDTO(

        // identificador único do registro
        Long id,
        Long produtoUnidadeId,
        Long produtoId,
        String produtoNome,
        Long unidadeId,
        String unidadeNome,
        // identificador do pedido associado, quando houver
        Long pedidoId,
        // identificador do usuário associado
        Long usuarioId,
        // tipo de movimentação de estoque
        TipoMovimentacaoEstoque tipo,
        // quantidade de itens movimentados
        Integer quantidade,
        // saldo de estoque antes da movimentação
        Integer estoqueAnterior,
        // saldo de estoque após a movimentação
        Integer estoquePosterior,
        // justificativa da movimentação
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