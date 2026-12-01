package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// apresenta o saldo e a elegibilidade atual do cliente
public record FidelidadeResponseDTO(
        @Schema(example = "1")
        Long usuarioId,
        @Schema(example = "100")
        Long saldoPontos,
        @Schema(example = "true")
        boolean consentimentoValido
) {}