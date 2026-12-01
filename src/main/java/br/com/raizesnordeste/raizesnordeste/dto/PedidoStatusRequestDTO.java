package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.enums.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

// representa a solicitação de atualização do status de um pedido
public record PedidoStatusRequestDTO(

        // documenta os destinos permitidos no fluxo operacional
        // a camada de serviço valida a transição conforme o status atual
        @NotNull(message = "O status do pedido é obrigatório.")
        @Schema(
                description = "Transições permitidas: "
                        + "RECEBIDO para EM_PREPARO; "
                        + "EM_PREPARO para PRONTO; "
                        + "PRONTO para CONCLUIDO. "
                        + "Transições inválidas retornam HTTP 409.",
                example = "EM_PREPARO",
                allowableValues = {
                        "EM_PREPARO",
                        "PRONTO",
                        "CONCLUIDO"
                }
        )
        StatusPedido status

) {
}