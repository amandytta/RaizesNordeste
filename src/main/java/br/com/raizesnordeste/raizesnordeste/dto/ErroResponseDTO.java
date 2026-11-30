package br.com.raizesnordeste.raizesnordeste.dto;

import java.time.LocalDateTime;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record ErroResponseDTO(
        // data e hora do erro
        LocalDateTime timestamp,
        // código HTTP da resposta
        int status,
        // descrição do status de erro
        String erro,
        // mensagem explicativa do erro
        String mensagem,
        // URI da requisição que originou o erro
        String caminho
) {
}