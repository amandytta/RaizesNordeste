package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.enums.MetodoPagamento;
import br.com.raizesnordeste.raizesnordeste.enums.ResultadoPagamentoMock;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

// representa os dados necessários para solicitar um pagamento simulado
public record PagamentoRequestDTO(

        // identifica o método escolhido para realizar o pagamento
        @NotNull(message = "O método de pagamento é obrigatório.")
        @Schema(example = "PIX")
        MetodoPagamento metodo,

        // identifica o resultado desejado na simulação acadêmica
        @NotNull(message = "O resultado da simulação é obrigatório.")
        @Schema(example = "APROVADO")
        ResultadoPagamentoMock resultadoSimulado

) {
}
