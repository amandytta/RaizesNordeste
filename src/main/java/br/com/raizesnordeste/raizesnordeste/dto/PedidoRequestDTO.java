package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.enums.CanalPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ArraySchema;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

// representa os dados necessários para cadastrar um novo pedido
public record PedidoRequestDTO(

        // identifica a unidade responsável pelo atendimento
        @NotNull(message = "O identificador da unidade é obrigatório.")
        @Positive(message = "O identificador da unidade deve ser positivo.")
        @Schema(example = "1")
        Long unidadeId,

        // identifica o canal utilizado para realizar o pedido
        @NotNull(message = "O canal do pedido é obrigatório.")
        @Schema(example = "APP")
        CanalPedido canalPedido,

        // exige entre 1 e 100 itens e documenta os limites no OpenAPI
        @NotEmpty(message = "O pedido deve possuir pelo menos um item.")
        @Size(min = 1, max = 100, message = "O pedido deve possuir de 1 a 100 itens.")
        @ArraySchema(
                minItems = 1,
                maxItems = 100,
                arraySchema = @Schema(
                        description = "Itens do pedido. Deve conter de 1 a 100 itens."
                )
        )
        List<
                @NotNull(message = "O item do pedido não pode ser nulo.")
                @Valid ItemPedidoRequestDTO
                > itens

) {
}
