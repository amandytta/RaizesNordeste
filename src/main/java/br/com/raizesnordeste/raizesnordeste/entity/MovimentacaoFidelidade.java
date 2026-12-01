package br.com.raizesnordeste.raizesnordeste.entity;

import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoFidelidade;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

// representa um evento do histórico de pontos no banco de dados
@Entity
@Table(name = "movimentacao_fidelidade")
public class MovimentacaoFidelidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // mapeia fidelidade conforme a migration
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fidelidade_id", nullable = false, updatable = false)
    private Fidelidade fidelidade;

    // mapeia pedido conforme a migration
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", unique = true, updatable = false)
    private Pedido pedido;

    // mapeia tipo conforme a migration
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20, updatable = false)
    private TipoMovimentacaoFidelidade tipo;

    // mapeia pontos conforme a migration
    @Column(nullable = false, updatable = false)
    private Long pontos;

    // mapeia saldoAnterior conforme a migration
    @Column(name = "saldo_anterior", nullable = false, updatable = false)
    private Long saldoAnterior;

    // mapeia saldoPosterior conforme a migration
    @Column(name = "saldo_posterior", nullable = false, updatable = false)
    private Long saldoPosterior;

    // mapeia motivo conforme a migration
    @Column(nullable = false, length = 255, updatable = false)
    private String motivo;

    // mapeia dataMovimentacao conforme a migration
    @Column(name = "data_movimentacao", nullable = false, updatable = false)
    private LocalDateTime dataMovimentacao;

    // registra a data antes da inserção
    @PrePersist
    void antesDeInserir() { if (dataMovimentacao == null) dataMovimentacao = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Fidelidade getFidelidade() { return fidelidade; }
    public void setFidelidade(Fidelidade fidelidade) { this.fidelidade = fidelidade; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public TipoMovimentacaoFidelidade getTipo() { return tipo; }
    public void setTipo(TipoMovimentacaoFidelidade tipo) { this.tipo = tipo; }
    public Long getPontos() { return pontos; }
    public void setPontos(Long pontos) { this.pontos = pontos; }
    public Long getSaldoAnterior() { return saldoAnterior; }
    public void setSaldoAnterior(Long saldoAnterior) { this.saldoAnterior = saldoAnterior; }
    public Long getSaldoPosterior() { return saldoPosterior; }
    public void setSaldoPosterior(Long saldoPosterior) { this.saldoPosterior = saldoPosterior; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public LocalDateTime getDataMovimentacao() { return dataMovimentacao; }
}
