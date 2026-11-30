package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.Produto;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record ProdutoResponseDTO(

        // identificador único do registro
        Long id,
        Long categoriaId,
        // nome utilizado na identificação do registro
        String nome,
        // descrição complementar do registro
        String descricao,
        // endereço da imagem do produto
        String imagemUrl,
        // indica se o registro está ativo
        Boolean ativo

) {

    // converte a entidade persistida em um DTO, definindo os campos expostos pela API
    public static ProdutoResponseDTO fromEntity(Produto produto) {

        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getCategoria().getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getImagemUrl(),
                produto.getAtivo()
        );
    }
}