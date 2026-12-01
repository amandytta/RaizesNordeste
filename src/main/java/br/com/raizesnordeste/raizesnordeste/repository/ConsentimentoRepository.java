package br.com.raizesnordeste.raizesnordeste.repository;

import br.com.raizesnordeste.raizesnordeste.entity.Consentimento;
import br.com.raizesnordeste.raizesnordeste.enums.FinalidadeConsentimento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;


// disponibiliza as operações de persistência e consulta dos consentimentos
public interface ConsentimentoRepository
        extends JpaRepository<Consentimento, Long> {

    // recupera uma página do histórico de consentimentos de um usuário
    Page<Consentimento> findByUsuarioIdOrderByDataRegistroDescIdDesc(
            Long usuarioId,
            Pageable pageable
    );

    // recupera o histórico de uma finalidade específica
    Page<Consentimento> findByUsuarioIdAndFinalidadeOrderByDataRegistroDescIdDesc(
            Long usuarioId,
            FinalidadeConsentimento finalidade,
            Pageable pageable
    );

    // recupera a decisão mais recente do usuário para uma finalidade
    Optional<Consentimento> findFirstByUsuarioIdAndFinalidadeOrderByDataRegistroDescIdDesc(
            Long usuarioId,
            FinalidadeConsentimento finalidade
    );
}