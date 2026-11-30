package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// repositório Spring Data JPA: herda operações de persistência e declara consultas derivadas dos nomes dos métodos
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // lista produtos vinculados à categoria informada
    List<Produto> findByCategoriaId(Long categoriaId);

    // lista somente produtos ativos
    List<Produto> findByAtivoTrue();

    // verifica duplicidade de nome dentro da categoria
    boolean existsByNomeAndCategoriaId(String nome, Long categoriaId);
}