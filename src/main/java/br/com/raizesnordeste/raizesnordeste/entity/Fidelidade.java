package br.com.raizesnordeste.raizesnordeste.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoFidelidade;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// representa a conta de pontos do cliente no banco de dados
@Entity
@Table(name = "fidelidade")
public class Fidelidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // mapeia usuario conforme a migration
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    // mapeia saldoPontos conforme a migration
    @Column(name = "saldo_pontos", nullable = false)
    private Long saldoPontos = 0L;

    // mapeia dataCriacao conforme a migration
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    // mapeia dataAtualizacao conforme a migration
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    // registra a data antes da inserção
    @PrePersist
    void antesDeInserir() { if (dataCriacao == null) dataCriacao = LocalDateTime.now(); }

    // atualiza a data quando o saldo é alterado
    @PreUpdate
    void antesDeAtualizar() { dataAtualizacao = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Long getSaldoPontos() { return saldoPontos; }
    public void setSaldoPontos(Long saldoPontos) { this.saldoPontos = saldoPontos; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
}
