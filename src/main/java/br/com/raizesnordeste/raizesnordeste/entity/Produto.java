package br.com.raizesnordeste.raizesnordeste.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// mapeia a classe como entidade gerenciada pelo JPA
@Entity
@Table(name = "produto")
public class Produto {

    // define a chave primária; IDENTITY utiliza o identificador gerado pelo banco
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // nome utilizado na identificação do registro
    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    // descrição complementar do registro
    @Column(name = "descricao", length = 500)
    private String descricao;

    // endereço da imagem do produto
    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    // indica se o registro está ativo
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    // data de criação do registro
    @Column(name = "data_criacao", nullable = false, updatable = false)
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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }
}