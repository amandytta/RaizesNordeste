package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// contrato imutável de entrada da API, com validação dos campos pelas anotações Jakarta
public record UnidadeRequestDTO(

        // exige texto não nulo, não vazio e não composto apenas por espaços
        @NotBlank
        @Size(max = 100)
        @Schema(example = "Raízes do Nordeste - Centro")
        String nome,

        @NotBlank
        @Pattern(regexp = "\\d{14}",
                message = "O CNPJ deve conter 14 dígitos")
        @Schema(example = "12345678000195")
        String cnpj,

        // limita o comprimento do texto, permitindo ausência quando não há restrição de obrigatoriedade
        @Size(max = 20)
        @Schema(example = "21900000000")
        String telefone,

        // valida o formato do e-mail quando informado
        @Email
        @Size(max = 150)
        @Schema(example = "cliente@example.com")
        String email,

        @NotBlank
        @Pattern(regexp = "\\d{8}",
                message = "O CEP deve conter 8 dígitos")
        @Schema(example = "20040002")
        String cep,

        @NotBlank
        @Size(max = 150)
        String logradouro,

        @NotBlank
        @Size(max = 20)
        String numero,

        @Size(max = 100)
        String complemento,

        @NotBlank
        @Size(max = 100)
        String bairro,

        @NotBlank
        @Size(max = 100)
        String cidade,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}",
                message = "Informe a sigla do estado com duas letras maiúsculas")
        @Schema(example = "RJ")
        String estado

) {
}
