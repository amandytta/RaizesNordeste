package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// contrato imutável de entrada da API, com validação dos campos pelas anotações Jakarta
public record CategoriaRequestDTO(

        // exige texto não nulo, não vazio e não composto apenas por espaços
        @NotBlank(message = "O nome da categoria é obrigatório.")
        @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres.")
        @Schema(example = "Pratos regionais")
        String nome,

        // limita o comprimento do texto, permitindo ausência quando não há restrição de obrigatoriedade
        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
        String descricao

) {
}