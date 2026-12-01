package br.com.raizesnordeste.raizesnordeste.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// mapeia a classe como entidade gerenciada pelo JPA
@Entity
@Table(name = "categoria")
public class Categoria {

    // define a chave primária; IDENTITY utiliza o identificador gerado pelo banco
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nome utilizado na identificação do registro
    @Column(name = "nome", nullable = false, unique = true, length = 80)
    private String nome;

    // descrição complementar do registro
    @Column(name = "descricao", length = 255)
    private String descricao;

    // indica se o registro está ativo
    @Column(name = "ativa", nullable = false)
    private Boolean ativa = true;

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

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }
}