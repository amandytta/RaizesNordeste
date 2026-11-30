package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// repositório Spring Data JPA: herda operações de persistência e declara consultas derivadas dos nomes dos métodos
public interface UnidadeRepository extends JpaRepository<Unidade, Long> {

    // busca a unidade pelo CNPJ
    Optional<Unidade> findByCnpj(String cnpj);

    // verifica a existência de uma unidade com o CNPJ informado
    boolean existsByCnpj(String cnpj);
}