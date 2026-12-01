package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.FidelidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.MovimentacaoFidelidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.*;
import br.com.raizesnordeste.raizesnordeste.enums.FinalidadeConsentimento;
import br.com.raizesnordeste.raizesnordeste.enums.StatusPagamento;
import br.com.raizesnordeste.raizesnordeste.enums.TipoMovimentacaoFidelidade;
import br.com.raizesnordeste.raizesnordeste.repository.FidelidadeRepository;
import br.com.raizesnordeste.raizesnordeste.repository.MovimentacaoFidelidadeRepository;
import br.com.raizesnordeste.raizesnordeste.repository.UsuarioRepository;
import br.com.raizesnordeste.raizesnordeste.util.PaginacaoUtils;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.Map;

// centraliza as regras de saldo, consentimento e histórico de fidelidade
@Service
public class FidelidadeService {
    private static final long PONTOS_RESGATE = 100L;
    private final FidelidadeRepository contas;
    private final MovimentacaoFidelidadeRepository movimentos;
    private final UsuarioRepository usuarios;
    private final ConsentimentoService consentimentos;
    private final AuditoriaService auditoria;

    public FidelidadeService(FidelidadeRepository contas,
            MovimentacaoFidelidadeRepository movimentos, UsuarioRepository usuarios,
            ConsentimentoService consentimentos, AuditoriaService auditoria) {
        this.contas = contas;
        this.movimentos = movimentos;
        this.usuarios = usuarios;
        this.consentimentos = consentimentos;
        this.auditoria = auditoria;
    }

    // somente clientes ativos podem participar do programa
    private boolean clienteAtivo(Usuario u) {
        return Boolean.TRUE.equals(u.getAtivo()) && u.getPerfis().size() == 1
                && u.getPerfis().stream().anyMatch(p -> "CLIENTE".equals(p.getNome()));
    }

    private Usuario cliente(String email) {
        return usuarios.findByEmail(email).filter(this::clienteAtivo)
                .orElseThrow(() -> new AccessDeniedException("Acesso exclusivo de clientes ativos."));
    }

    private boolean consentimento(Usuario u) {
        return consentimentos.possuiConsentimentoValido(u.getId(), FinalidadeConsentimento.FIDELIDADE);
    }

    // consulta não cria conta e preserva acesso ao histórico após revogação
    @Transactional(readOnly = true)
    public FidelidadeResponseDTO consultarSaldo(String email) {
        Usuario u = cliente(email);
        return new FidelidadeResponseDTO(u.getId(), contas.findByUsuarioId(u.getId())
                .map(Fidelidade::getSaldoPontos).orElse(0L), consentimento(u));
    }

    // consulta o historico paginado do cliente autenticado
    @Transactional(readOnly = true)
    public Page<MovimentacaoFidelidadeResponseDTO> listarHistorico(
            String email,
            int pagina,
            int tamanho
    ) {

        // garante que somente clientes ativos consultem seu historico
        Usuario u = cliente(email);

        // consulta os registros com paginacao diretamente no banco
        // preserva a ordenacao cronologica definida pelo repositorio
        return movimentos
                .findByFidelidadeUsuarioIdOrderByDataMovimentacaoDescIdDesc(
                        u.getId(),
                        PaginacaoUtils.criar(pagina, tamanho)
                )
                .map(this::converter);
    }

    // exige a transação do pagamento; o bloqueio do usuário também serializa a primeira criação da conta e as decisões de consentimento
    @Transactional(propagation = Propagation.MANDATORY)
    public void creditarPorPagamento(Pagamento pagamento, Usuario operador) {
        Pedido pedido = pagamento.getPedido();
        if (pagamento.getStatus() != StatusPagamento.APROVADO || pedido.getUsuario() == null) return;
        Usuario u = usuarios.findByIdComBloqueio(pedido.getUsuario().getId()).orElseThrow();
        if (!clienteAtivo(u) || !consentimento(u) || movimentos.existsByPedidoId(pedido.getId())) return;
        long pontos = pagamento.getValor().setScale(0, RoundingMode.DOWN).longValueExact();
        if (pontos <= 0) return;
        Fidelidade conta = contas.findByUsuarioIdComBloqueio(u.getId()).orElseGet(() -> {
            Fidelidade nova = new Fidelidade();
            nova.setUsuario(u);
            nova.setSaldoPontos(0L);
            return contas.save(nova);
        });
        registrar(conta, pedido, TipoMovimentacaoFidelidade.CREDITO, pontos,
                "Crédito por pagamento aprovado", operador);
    }

    // cada resgate debita exatamente 100 pontos; não gera desconto financeiro real
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MovimentacaoFidelidadeResponseDTO resgatar(String email) {
        Usuario u = usuarios.findByIdComBloqueio(cliente(email).getId()).orElseThrow();
        if (!clienteAtivo(u)) throw new AccessDeniedException("Acesso exclusivo de clientes ativos.");
        if (!consentimento(u)) throw new IllegalArgumentException("Consentimento de fidelidade inválido.");
        Fidelidade conta = contas.findByUsuarioIdComBloqueio(u.getId())
                .orElseThrow(() -> new IllegalArgumentException("Saldo de pontos insuficiente."));
        if (conta.getSaldoPontos() < PONTOS_RESGATE) {
            throw new IllegalArgumentException("Saldo de pontos insuficiente.");
        }
        return converter(registrar(conta, null, TipoMovimentacaoFidelidade.RESGATE,
                PONTOS_RESGATE, "Benefício simulado de R$ 5,00, sem desconto real", u));
    }

    // persiste saldo, histórico e auditoria atomicamente
    private MovimentacaoFidelidade registrar(Fidelidade conta, Pedido pedido,
            TipoMovimentacaoFidelidade tipo, long pontos, String motivo, Usuario operador) {
        long anterior = conta.getSaldoPontos();
        long posterior = tipo == TipoMovimentacaoFidelidade.CREDITO
                ? Math.addExact(anterior, pontos) : Math.subtractExact(anterior, pontos);
        conta.setSaldoPontos(posterior);
        MovimentacaoFidelidade m = new MovimentacaoFidelidade();
        m.setFidelidade(conta);
        m.setPedido(pedido);
        m.setTipo(tipo);
        m.setPontos(pontos);
        m.setSaldoAnterior(anterior);
        m.setSaldoPosterior(posterior);
        m.setMotivo(motivo);
        m = movimentos.save(m);
        auditoria.registrar(operador, tipo.name(), "FIDELIDADE", m.getId(),
                Map.of("usuarioId", conta.getUsuario().getId(), "pontos", pontos,
                        "saldoAnterior", anterior, "saldoPosterior", posterior));
        return m;
    }

    private MovimentacaoFidelidadeResponseDTO converter(MovimentacaoFidelidade m) {
        return new MovimentacaoFidelidadeResponseDTO(m.getId(),
                m.getPedido() == null ? null : m.getPedido().getId(), m.getTipo(),
                m.getPontos(), m.getSaldoAnterior(), m.getSaldoPosterior(),
                m.getMotivo(), m.getDataMovimentacao());
    }
}