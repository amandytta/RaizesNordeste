package br.com.raizesnordeste.raizesnordeste.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

// representa uma resposta paginada genérica da API
// permite reutilizar o mesmo contrato em diferentes módulos
public record PaginaResponseDTO<T>(

        // registros encontrados na página atual
        List<T> conteudo,

        // numero da página, iniciando em zero
        @Schema(example = "0")
        int pagina,

        // tamanho solicitado para a página
        @Schema(example = "20")
        int tamanho,

        // quantidade total de registros encontrados
        @Schema(example = "1")
        long totalElementos,

        // quantidade total de páginas
        @Schema(example = "1")
        int totalPaginas,

        // indica se esta é a primeira página
        @Schema(example = "true")
        boolean primeira,

        // indica se esta é a última página
        @Schema(example = "true")
        boolean ultima
) {

    // converte uma página do Spring Data para o contrato da API
    public static <T> PaginaResponseDTO<T> fromPage(Page<T> page) {

        return new PaginaResponseDTO<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}