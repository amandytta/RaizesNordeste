package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// contrato imutável de entrada da API, com validação dos campos pelas anotações Jakarta
public record ProdutoUnidadeRequestDTO(

        // exige o preenchimento do campo; as demais restrições validam seu conteúdo
        @NotNull(message = "O produto é obrigatório.")
        @Positive(message = "O ID do produto deve ser positivo.")
        @Schema(example = "1")
        Long produtoId,

        @NotNull(message = "A unidade é obrigatória.")
        @Positive(message = "O ID da unidade deve ser positivo.")
        @Schema(example = "1")
        Long unidadeId,

        @NotNull(message = "O preço é obrigatório.")
        @DecimalMin(
                value = "0.01",
                message = "O preço deve ser maior que zero."
        )
        @Digits(
                integer = 8,
                fraction = 2,
                message = "O preço deve possuir até 8 dígitos inteiros e 2 casas decimais."
        )
        @Schema(example = "12.50")
        BigDecimal preco,

        @NotNull(message = "A disponibilidade é obrigatória.")
        @Schema(example = "true")
        Boolean disponivel

) {
}
