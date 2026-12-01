package br.com.raizesnordeste.raizesnordeste.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

// mapeia a classe como entidade gerenciada pelo JPA
@Entity
@Table(name = "usuario")
public class Usuario {

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Set<Perfil> getPerfis() {
        return perfis;
    }

    public void setPerfis(Set<Perfil> perfis) {
        this.perfis = perfis;
    }

    // define a chave primária; IDENTITY utiliza o identificador gerado pelo banco
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nome utilizado na identificação do registro
    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    // endereço de e-mail
    @Column(name = "email", nullable = false,
            unique = true, length = 150)
    private String email;

    // hash da senha, não a senha em texto puro
    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    // indica se o registro está ativo
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    // data de criação do registro
    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    // data da última atualização
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    // construtor sem argumentos utilizado pelo JPA
    public Usuario() {
    }

    // executa antes da primeira persistência para preencher a data de criação ou registro
    @PrePersist
    public void antesDeSalvar() {
        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }
    }

    // executa antes de uma atualização para registrar sua data
    @PreUpdate
    public void antesDeAtualizar() {
        dataAtualizacao = LocalDateTime.now();
    }

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuario_perfil",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "perfil_id")
    )
    private Set<Perfil> perfis = new HashSet<>();
}