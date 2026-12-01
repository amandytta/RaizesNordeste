package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.enums.CanalPedido;
import br.com.raizesnordeste.raizesnordeste.enums.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// representa os dados completos de um pedido retornados pela API
public record PedidoResponseDTO(

        // identificador único do pedido
        @Schema(example = "1")
        Long id,

        // identificação da unidade responsável pelo atendimento
        @Schema(example = "1")
        Long unidadeId,

        // nome da unidade responsável pelo atendimento
        String unidadeNome,

        // identificador do usuário associado ao pedido
        @Schema(example = "1")
        Long usuarioId,

        // canal utilizado para realizar o pedido
        @Schema(example = "APP")
        CanalPedido canalPedido,

        // situação atual do pedido
        StatusPedido status,

        // valor total calculado pelo backend
        @Schema(example = "25.00")
        BigDecimal valorTotal,

        // lista dos itens associados ao pedido
        List<ItemPedidoResponseDTO> itens,

        // data e horário de criação
        LocalDateTime dataCriacao,

        // data e horário da última atualização
        LocalDateTime dataAtualizacao

) {
}
