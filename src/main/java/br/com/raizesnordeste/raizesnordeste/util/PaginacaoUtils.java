package br.com.raizesnordeste.raizesnordeste.util;

import br.com.raizesnordeste.raizesnordeste.exception.DadosInvalidosException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

// centraliza as regras de paginação utilizadas pela API
public final class PaginacaoUtils {

    // define o limite máximo de registros por página
    public static final int TAMANHO_MAXIMO = 100;

    // impede a instanciação da classe utilitária
    private PaginacaoUtils() {
    }

    // valida os parâmetros recebidos pelo endpoint
    public static void validar(int pagina, int tamanho) {

        if (pagina < 0) {
            throw new DadosInvalidosException(
                    "A página não pode ser negativa."
            );
        }

        if (tamanho < 1 || tamanho > TAMANHO_MAXIMO) {
            throw new DadosInvalidosException(
                    "O tamanho da página deve estar entre 1 e 100."
            );
        }
    }

    // cria uma paginação sem ordenacao adicional
    public static Pageable criar(int pagina, int tamanho) {

        validar(pagina, tamanho);

        return PageRequest.of(pagina, tamanho);
    }

    // cria uma paginação com ordenacao definida pelo serviço
    public static Pageable criar(
            int pagina,
            int tamanho,
            Sort ordenacao
    ) {

        validar(pagina, tamanho);

        return PageRequest.of(pagina, tamanho, ordenacao);
    }
}