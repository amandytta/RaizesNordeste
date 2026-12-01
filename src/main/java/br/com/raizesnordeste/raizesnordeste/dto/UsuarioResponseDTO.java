package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

// representa os dados do usuário retornados pela API, sem expor senhas ou hashes de autenticação
public record UsuarioResponseDTO(

        // identificador único do usuário
        @Schema(example = "1")
        Long id,

        // nome cadastrado do usuário
        @Schema(example = "Pessoa Exemplo")
        String nome,

        // endereço de e-mail cadastrado
        @Schema(example = "cliente@example.com")
        String email,

        // indica se a conta esta ativa
        @Schema(example = "true")
        Boolean ativo,

        // contem os nomes dos perfis associados ao usuário
        Set<String> perfis

) {

    // evita a exposição de dados pessoais caso o DTO seja convertido em texto para logs
    @Override
    public String toString() {
        return "UsuarioResponseDTO[dados protegidos]";
    }
}
