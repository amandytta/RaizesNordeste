package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// repositório Spring Data JPA: herda operações de persistência e declara consultas derivadas dos nomes dos métodos
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // busca um registro pelo nome; Optional representa a possível ausência
    Optional<Categoria> findByNome(String nome);

    // verifica se já existe um registro com o nome informado
    boolean existsByNome(String nome);
}