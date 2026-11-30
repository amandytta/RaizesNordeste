package br.com.raizesnordeste.raizesnordeste.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// mapeia a classe como entidade gerenciada pelo JPA
@Entity
@Table(name = "produto_unidade")
public class ProdutoUnidade {

    // define a chave primária; IDENTITY utiliza o identificador gerado pelo banco
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_id", nullable = false)
    private Unidade unidade;

    // preço monetário com precisão decimal
    @Column(name = "preco", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal preco;

    // quantidade disponível no estoque da unidade
    @Column(name = "estoque", nullable = false)
    private Integer estoque = 0;

    // indica se o produto está disponível no cardápio
    @Column(name = "disponivel", nullable = false)
    private Boolean disponivel = true;

    // data de criação do registro
    @Column(name = "data_criacao", nullable = false,
            updatable = false)
    private LocalDateTime dataCriacao;

    // data da última atualização
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    // executa antes da primeira persistência para preencher a data de criação ou registro
    @PrePersist
    public void antesDeSalvar() {
        dataCriacao = LocalDateTime.now();
    }

    // executa antes de uma atualização para registrar sua data
    @PreUpdate
    public void antesDeAtualizar() {
        dataAtualizacao = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public Unidade getUnidade() {
        return unidade;
    }

    public void setUnidade(Unidade unidade) {
        this.unidade = unidade;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }

    public Boolean getDisponivel() {
        return disponivel;
    }

    public void setDisponivel(Boolean disponivel) {
        this.disponivel = disponivel;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }
}