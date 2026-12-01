package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoFidelidade;

import java.time.LocalDateTime;

// apresenta o histórico sem expor entidades ou credenciais
public record MovimentacaoFidelidadeResponseDTO(Long id, Long pedidoId, TipoMovimentacaoFidelidade tipo, Long pontos,
                                                Long saldoAnterior, Long saldoPosterior, String motivo,
                                                LocalDateTime dataMovimentacao) {
}
