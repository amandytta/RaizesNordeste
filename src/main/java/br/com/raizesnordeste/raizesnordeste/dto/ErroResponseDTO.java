package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

// representa o contrato padronizado de erros da API
public record ErroResponseDTO(

        // data e hora em que ocorreu o erro
        @Schema(description = "Data e hora da ocorrência do erro")
        LocalDateTime timestamp,

        // código HTTP correspondente ao erro
        @Schema(description = "Código HTTP da resposta")
        int status,

        // descrição do status HTTP
        @Schema(description = "Descrição do status HTTP")
        String erro,

        // mensagem explicativa sobre a ocorrência
        @Schema(description = "Mensagem explicativa do erro")
        String mensagem,

        // caminho da requisição que originou o erro
        @Schema(description = "Caminho da requisição")
        String caminho

) {
}