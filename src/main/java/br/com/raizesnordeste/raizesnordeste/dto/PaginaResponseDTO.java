package br.com.raizesnordeste.raizesnordeste.dto;

import org.springframework.data.domain.Page;

import java.util.List;

// representa uma resposta paginada genérica da API
// permite reutilizar o mesmo contrato em diferentes módulos
public record PaginaResponseDTO<T>(

        // registros encontrados na página atual
        List<T> conteudo,

        // numero da página, iniciando em zero
        int pagina,

        // tamanho solicitado para a página
        int tamanho,

        // quantidade total de registros encontrados
        long totalElementos,

        // quantidade total de páginas
        int totalPaginas,

        // indica se esta e a primeira pagina
        boolean primeira,

        // indica se esta e a ultima pagina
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