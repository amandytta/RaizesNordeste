package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.MovimentacaoEstoque;
import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoEstoque;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


// repositório Spring Data JPA: herda operações de persistência e declara consultas derivadas dos nomes dos métodos
public interface MovimentacaoEstoqueRepository
        extends JpaRepository<MovimentacaoEstoque, Long> {

    // lista movimentações da associação produto-unidade, da mais recente para a mais antiga
    Page<MovimentacaoEstoque>
    findByProdutoUnidadeIdOrderByDataMovimentacaoDescIdDesc(
            Long produtoUnidadeId, Pageable pageable
    );

    // lista movimentações de uma unidade em ordem decrescente de data
    Page<MovimentacaoEstoque>
    findByProdutoUnidadeUnidadeIdOrderByDataMovimentacaoDescIdDesc(
            Long unidadeId, Pageable pageable
    );

    // filtra movimentações pelo tipo, ordenando pela data mais recente
    Page<MovimentacaoEstoque>
    findByTipoOrderByDataMovimentacaoDescIdDesc(
            TipoMovimentacaoEstoque tipo, Pageable pageable
    );

    // lista todas as movimentações em ordem decrescente de data
    Page<MovimentacaoEstoque>
    findAllByOrderByDataMovimentacaoDescIdDesc(Pageable pageable);

}