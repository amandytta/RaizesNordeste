package br.com.raizesnordeste.raizesnordeste.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// mapeia a classe como entidade gerenciada pelo JPA
@Entity
@Table(name = "unidade")
public class Unidade {

    // define a chave primária; IDENTITY utiliza o identificador gerado pelo banco
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nome utilizado na identificação do registro
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    // CNPJ da unidade, armazenado sem pontuação
    @Column(name = "cnpj", nullable = false, unique = true, length = 14)
    private String cnpj;

    // telefone de contato
    @Column(name = "telefone", length = 20)
    private String telefone;

    // endereço de e-mail
    @Column(name = "email", length = 150)
    private String email;

    // CEP do endereço, armazenado sem pontuação
    @Column(name = "cep", nullable = false, length = 8)
    private String cep;

    // logradouro do endereço
    @Column(name = "logradouro", nullable = false, length = 150)
    private String logradouro;

    // número do endereço
    @Column(name = "numero", nullable = false, length = 20)
    private String numero;

    // complemento opcional do endereço
    @Column(name = "complemento", length = 100)
    private String complemento;

    // bairro do endereço
    @Column(name = "bairro", nullable = false, length = 100)
    private String bairro;

    // cidade do endereço
    @Column(name = "cidade", nullable = false, length = 100)
    private String cidade;

    // sigla do estado
    @Column(name = "estado", nullable = false, length = 2)
    private String estado;

    // indica se o registro está ativo
    @Column(name = "ativa", nullable = false)
    private Boolean ativa = true;

    // data de criação do registro
    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    // data da última atualização
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    // construtor sem argumentos utilizado pelo JPA
    public Unidade() {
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

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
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

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }
}