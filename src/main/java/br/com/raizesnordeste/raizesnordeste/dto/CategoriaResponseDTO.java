package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.Categoria;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record CategoriaResponseDTO(
        // identificador único do registro
        Long id,
        // nome utilizado na identificação do registro
        String nome,
        // descrição complementar do registro
        String descricao,
        // indica se o registro está ativo
        Boolean ativa
) {

    // converte a entidade persistida em um DTO, definindo os campos expostos pela API
    public static CategoriaResponseDTO fromEntity(Categoria categoria) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao(),
                categoria.getAtiva()
        );
    }
}