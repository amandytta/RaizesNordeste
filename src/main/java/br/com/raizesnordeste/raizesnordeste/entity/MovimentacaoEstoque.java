package br.com.raizesnordeste.raizesnordeste.entity;

import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoEstoque;
import jakarta.persistence.*;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// mapeia a classe como entidade gerenciada pelo JPA
@Entity
@Table(name = "movimentacao_estoque")
public class MovimentacaoEstoque {

    // define a chave primária; IDENTITY utiliza o identificador gerado pelo banco
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_unidade_id", nullable = false)
    private ProdutoUnidade produtoUnidade;

    // identificador do pedido associado, quando houver
    @Column(name = "pedido_id")
    private Long pedidoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    // armazena o nome do enum como texto, preservando os valores ENTRADA, SAIDA e AJUSTE
    @Enumerated(EnumType.STRING)

    // define explicitamente o tipo VARCHAR, garantindo compatibilidade com a coluna criada pelo Flyway
    @JdbcTypeCode(SqlTypes.VARCHAR)
    // tipo de movimentação de estoque
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoMovimentacaoEstoque tipo;

    // quantidade de itens movimentados
    @Column(nullable = false)
    private Integer quantidade;

    // saldo de estoque antes da movimentação
    @Column(name = "estoque_anterior", nullable = false)
    private Integer estoqueAnterior;

    // saldo de estoque após a movimentação
    @Column(name = "estoque_posterior", nullable = false)
    private Integer estoquePosterior;

    // justificativa da movimentação
    @Column(length = 255)
    private String motivo;

    // data e hora da movimentação
    @Column(name = "data_movimentacao", nullable = false, updatable = false)
    private LocalDateTime dataMovimentacao;

    // executa antes da primeira persistência para preencher a data de criação ou registro
    @PrePersist
    public void prePersist() {
        if (dataMovimentacao == null) {
            dataMovimentacao = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public ProdutoUnidade getProdutoUnidade() {
        return produtoUnidade;
    }

    public void setProdutoUnidade(ProdutoUnidade produtoUnidade) {
        this.produtoUnidade = produtoUnidade;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Long pedidoId) {
        this.pedidoId = pedidoId;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public TipoMovimentacaoEstoque getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacaoEstoque tipo) {
        this.tipo = tipo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Integer getEstoqueAnterior() {
        return estoqueAnterior;
    }

    public void setEstoqueAnterior(Integer estoqueAnterior) {
        this.estoqueAnterior = estoqueAnterior;
    }

    public Integer getEstoquePosterior() {
        return estoquePosterior;
    }

    public void setEstoquePosterior(Integer estoquePosterior) {
        this.estoquePosterior = estoquePosterior;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }
}