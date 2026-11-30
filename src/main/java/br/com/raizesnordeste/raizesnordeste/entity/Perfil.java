package br.com.raizesnordeste.raizesnordeste.entity;

import jakarta.persistence.*;

// mapeia a classe como entidade gerenciada pelo JPA
@Entity
@Table(name = "perfil")
public class Perfil {

    // define a chave primária; IDENTITY utiliza o identificador gerado pelo banco
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nome utilizado na identificação do registro
    @Column(name = "nome", nullable = false,
            unique = true, length = 30)
    private String nome;

    // descrição complementar do registro
    @Column(name = "descricao", length = 150)
    private String descricao;

    // construtor sem argumentos utilizado pelo JPA
    public Perfil() {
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
}