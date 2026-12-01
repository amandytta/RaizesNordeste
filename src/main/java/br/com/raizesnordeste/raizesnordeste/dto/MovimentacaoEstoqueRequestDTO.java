package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoEstoque;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// contrato imutável de entrada da API, com validação dos campos pelas anotações Jakarta
public record MovimentacaoEstoqueRequestDTO(

        // exige o preenchimento do campo; as demais restrições validam seu conteúdo
        @NotNull(message = "O produto da unidade é obrigatório.")
        @Positive(message = "O ID do produto da unidade deve ser positivo.")
        @Schema(example = "1")
        Long produtoUnidadeId,

        // documenta os tipos permitidos para movimentações manuais
        @NotNull(message = "O tipo de movimentação é obrigatório.")
        @Schema(
                description = "Tipos permitidos: ENTRADA e SAIDA. "
                        + "O tipo AJUSTE não está disponível no MVP e retorna HTTP 409.",
                example = "ENTRADA",
                allowableValues = {"ENTRADA", "SAIDA"}
        )
        TipoMovimentacaoEstoque tipo,

        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        @Schema(example = "2")
        Integer quantidade,

        // exige texto não nulo, não vazio e não composto apenas por espaços
        @NotBlank(message = "O motivo da movimentação é obrigatório.")
        @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres.")
        @Schema(example = "Recebimento de mercadoria")
        String motivo

) {
}
