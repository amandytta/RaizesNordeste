package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// contrato imutável de entrada da API, com validação dos campos pelas anotações Jakarta
public record ProdutoRequestDTO(

        // exige o preenchimento do campo; as demais restrições validam seu conteúdo
        @NotNull(message = "A categoria é obrigatória.")
        @Positive(message = "O ID da categoria deve ser positivo.")
        @Schema(example = "1")
        Long categoriaId,

        // exige texto não nulo, não vazio e não composto apenas por espaços
        @NotBlank(message = "O nome do produto é obrigatório.")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
        @Schema(example = "Cuscuz nordestino")
        String nome,

        // limita o comprimento do texto, permitindo ausência quando não há restrição de obrigatoriedade
        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")
        String descricao,

        @Size(max = 500, message = "A URL da imagem deve ter no máximo 500 caracteres.")
        String imagemUrl

) {
}
