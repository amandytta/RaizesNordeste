package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// repositório Spring Data JPA: herda operações de persistência e declara consultas derivadas dos nomes dos métodos
public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    // busca um registro pelo nome; Optional representa a possível ausência
    Optional<Perfil> findByNome(String nome);
}