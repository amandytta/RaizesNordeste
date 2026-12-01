package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

// representa os dados de auditoria disponibilizados pela API
public record AuditoriaResponseDTO(

        // identificador do evento
        @Schema(example = "1")
        Long id,

        // identificador do usuário responsável pela operação
        @Schema(example = "1")
        Long usuarioId,

        // ação realizada
        String acao,

        // entidade afetada
        String entidade,

        // identificador do registro afetado
        @Schema(example = "1")
        Long registroId,

        // informações complementares da operação
        Map<String, Object> detalhes,

        // data e hora do evento
        LocalDateTime dataEvento

) {
}