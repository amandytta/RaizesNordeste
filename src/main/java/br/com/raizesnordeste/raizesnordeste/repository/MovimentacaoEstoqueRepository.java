package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.MovimentacaoEstoque;
import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// repositório Spring Data JPA: herda operações de persistência e declara consultas derivadas dos nomes dos métodos
public interface MovimentacaoEstoqueRepository
        extends JpaRepository<MovimentacaoEstoque, Long> {

    // lista movimentações da associação produto-unidade, da mais recente para a mais antiga
    List<MovimentacaoEstoque>
    findByProdutoUnidadeIdOrderByDataMovimentacaoDesc(
            Long produtoUnidadeId
    );

    // lista movimentações de uma unidade em ordem decrescente de data
    List<MovimentacaoEstoque>
    findByProdutoUnidadeUnidadeIdOrderByDataMovimentacaoDesc(
            Long unidadeId
    );

    // filtra movimentações pelo tipo, ordenando pela data mais recente
    List<MovimentacaoEstoque>
    findByTipoOrderByDataMovimentacaoDesc(
            TipoMovimentacaoEstoque tipo
    );

    // lista todas as movimentações em ordem decrescente de data
    List<MovimentacaoEstoque>
    findAllByOrderByDataMovimentacaoDesc();

}