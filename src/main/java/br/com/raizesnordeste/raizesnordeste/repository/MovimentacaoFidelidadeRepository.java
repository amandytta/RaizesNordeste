package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.MovimentacaoFidelidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MovimentacaoFidelidadeRepository extends JpaRepository<MovimentacaoFidelidade, Long> {
    // verifica se o pedido já gerou crédito
    boolean existsByPedidoId(Long pedidoId);

    // consulta o histórico paginado, do evento mais recente ao mais antigo
    Page<MovimentacaoFidelidade> findByFidelidadeUsuarioIdOrderByDataMovimentacaoDescIdDesc(Long usuarioId, Pageable pageable);
}
