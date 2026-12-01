package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.enums.CanalPedido;
import br.com.raizesnordeste.raizesnordeste.enums.FinalidadeConsentimento;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

// representa um registro do histórico de consentimentos
public record ConsentimentoResponseDTO(

        // identificador único do registro
        @Schema(example = "1")
        Long id,

        // identificador do usuário responsável pela decisão
        @Schema(example = "1")
        Long usuarioId,

        // finalidade do tratamento de dados
        @Schema(example = "FIDELIDADE")
        FinalidadeConsentimento finalidade,

        // versão do termo associada à decisão
        @Schema(example = "1.0")
        String versaoTermo,

        // indica se o consentimento foi concedido
        @Schema(example = "true")
        Boolean concedido,

        // data e horário do registro da decisão
        LocalDateTime dataRegistro,

        // canal de origem do consentimento
        @Schema(example = "APP")
        CanalPedido origem

) {
}