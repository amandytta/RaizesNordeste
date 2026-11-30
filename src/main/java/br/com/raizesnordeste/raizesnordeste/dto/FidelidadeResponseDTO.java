package br.com.raizesnordeste.raizesnordeste.dto;

// apresenta o saldo e a elegibilidade atual do cliente
public record FidelidadeResponseDTO(Long usuarioId, Long saldoPontos, boolean consentimentoValido) {}
