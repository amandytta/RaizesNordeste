package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.Categoria;
import io.swagger.v3.oas.annotations.media.Schema;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record CategoriaResponseDTO(

        // identificador único da categoria
        @Schema(example = "1")
        Long id,

        // nome utilizado na identificação da categoria
        @Schema(example = "Pratos regionais")
        String nome,

        // descrição complementar da categoria
        @Schema(example = "Pratos tradicionais da culinária nordestina")
        String descricao,

        // indica se a categoria está ativa
        @Schema(example = "true")
        Boolean ativa

) {

    // converte a entidade persistida em um DTO,
    // definindo os campos expostos pela API
    public static CategoriaResponseDTO fromEntity(Categoria categoria) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao(),
                categoria.getAtiva()
        );
    }
}