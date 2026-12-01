package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// representa a resposta retornada após uma autenticação bem-sucedida
public record LoginResponseDTO(

        // token JWT utilizado para acessar os endpoints protegidos
        @Schema(example = "TOKEN_JWT_FICTICIO")
        String token,

        // tipo de autenticação utilizado nas requisições
        @Schema(example = "Bearer")
        String tipo,

        // tempo de validade do token em segundos
        @Schema(example = "3600")
        long expiraEm

) {

    // evita a exposição acidental do token JWT em logs
    @Override
    public String toString() {
        return "LoginResponseDTO[token protegido, tipo="
                + tipo + ", expiraEm=" + expiraEm + "]";
    }
}
