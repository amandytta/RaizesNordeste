package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

// representa os dados de um item retornados pela API
public record ItemPedidoResponseDTO(

        // identificador do item do pedido
        @Schema(example = "1")
        Long id,

        // identificador da associação entre produto e unidade
        @Schema(example = "1")
        Long produtoUnidadeId,

        // nome do produto registrado no momento da compra
        String nomeProduto,

        // quantidade adquirida
        @Schema(example = "2")
        Integer quantidade,

        // preço unitário registrado no momento da compra
        BigDecimal precoUnitario,

        // valor total correspondente ao item
        BigDecimal subtotal

) {
}