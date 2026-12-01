package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.Fidelidade;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FidelidadeRepository extends JpaRepository<Fidelidade, Long> {
    // consulta a conta pelo proprietário
    Optional<Fidelidade> findByUsuarioId(Long usuarioId);

    // bloqueia uma conta existente durante a alteração do saldo
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Fidelidade f WHERE f.usuario.id = :usuarioId")
    Optional<Fidelidade> findByUsuarioIdComBloqueio(@Param("usuarioId") Long usuarioId);
}
