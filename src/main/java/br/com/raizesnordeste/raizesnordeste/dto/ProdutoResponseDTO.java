package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.Produto;
import io.swagger.v3.oas.annotations.media.Schema;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record ProdutoResponseDTO(

        // identificador único do registro
        @Schema(example = "1")
        Long id,
        @Schema(example = "1")
        Long categoriaId,
        /// nome utilizado na identificação do produto
        @Schema(example = "Cuscuz nordestino")
        String nome,
        // descrição complementar do produto
        @Schema(example = "Cuscuz de milho tradicional")
        String descricao,
        // endereço da imagem do produto
        @Schema(example = "https://example.com/imagens/cuscuz.jpg")
        String imagemUrl,
        // indica se o registro está ativo
        @Schema(example = "true")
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
