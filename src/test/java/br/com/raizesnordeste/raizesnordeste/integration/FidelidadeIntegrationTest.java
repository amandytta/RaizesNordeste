package br.com.raizesnordeste.raizesnordeste.integration;

import com.jayway.jsonpath.JsonPath;
import java.util.concurrent.*;
import java.util.Collections;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// valida as regras de fidelidade utilizando a API e o banco de testes
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FidelidadeIntegrationTest {

    // senha utilizada exclusivamente pelos usuários fictícios dos testes
    private static final String SENHA_TESTE = "SenhaFidelidade@2026!";

    // dependências utilizadas durante os testes
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // armazena os dados criados para permitir uma limpeza específica
    private final List<String> emailsTeste = new ArrayList<>();
    private final List<String> cnpjsTeste = new ArrayList<>();
    private final List<String> categoriasTeste = new ArrayList<>();

    // confirma que os testes estão utilizando o ambiente isolado
    @BeforeEach
    void verificarAmbienteDeTestes() {

        assertEquals(
                "raizes_nordeste_test",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()",
                        String.class
                )
        );

        assertEquals(
                "raizes_test@localhost",
                jdbcTemplate.queryForObject(
                        "SELECT CURRENT_USER()",
                        String.class
                )
        );
    }

    private static final String BASE = "/api/fidelidade";

    // registra a decisão de fidelidade pela API real
    private void consentir(String t, boolean concedido) throws Exception {
        mockMvc.perform(post("/api/consentimentos").header("Authorization", "Bearer " + t)
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"finalidade":"FIDELIDADE","versaoTermo":"1.0","concedido":%s,"origem":"WEB"}
                """.formatted(concedido))).andExpect(status().isCreated());
    }

    private ResultActions saldo(String t) throws Exception {
        return mockMvc.perform(get(BASE+"/meu-saldo").header("Authorization","Bearer "+t));
    }
    private ResultActions historico(String t) throws Exception {
        return mockMvc.perform(get(BASE+"/meu-historico").header("Authorization","Bearer "+t));
    }
    private ResultActions resgatar(String t) throws Exception {
        return mockMvc.perform(post(BASE+"/resgates").header("Authorization","Bearer "+t));
    }
    // cria um pedido com preço conhecido, sem manipular o saldo de pontos
    private Long pedido(String t, String preco) throws Exception {
        Long u = criarUnidadeTeste();
        return cadastrarPedidoTeste(t,u,"APP",criarProdutoUnidadeTeste(u,preco,50),1);
    }
    private void conferirSaldo(String t, int pontos, boolean consentimento) throws Exception {
        saldo(t).andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
                .andExpect(jsonPath("$.saldoPontos").value(pontos))
                .andExpect(jsonPath("$.consentimentoValido").value(consentimento));
    }
    // F01, F07: conta inexistente, consulta e resgate sem saldo
    @Test void deveConsultarSaldoInicial() throws Exception {
        String email = criarUsuarioTeste("CLIENTE"), t = autenticarUsuario(email);
        conferirSaldo(t,0,false);
        historico(t).andExpect(status().isOk()).andExpect(jsonPath("$.totalElementos").value(0));
        resgatar(t).andExpect(status().isConflict());
        consentir(t,true);
        resgatar(t).andExpect(status().isConflict());
        assertEquals(0,jdbcTemplate.queryForObject("SELECT COUNT(*) FROM fidelidade WHERE usuario_id=?",Integer.class,buscarUsuarioId(email)));
    }
    // F02, F04, F05, F06, F07, F13: fluxo completo e auditoria
    @Test void deveCreditarResgatarEAuditar() throws Exception {
        String email = criarUsuarioTeste("CLIENTE"), t = autenticarUsuario(email);
        Long id = buscarUsuarioId(email);
        consentir(t,true);
        Long p = pedido(t,"150.90");
        pagar(t,p,"RECUSADO").andExpect(status().isCreated());
        conferirSaldo(t,0,true);
        pagar(t,p,"APROVADO").andExpect(status().isCreated());
        pagar(t,p,"APROVADO").andExpect(status().isConflict());
        conferirSaldo(t,150,true);
        historico(t).andExpect(status().isOk()).andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.conteudo[0].pedidoId").value(p))
                .andExpect(jsonPath("$.conteudo[0].tipo").value("CREDITO"))
                .andExpect(jsonPath("$.conteudo[0].pontos").value(150));
        resgatar(t).andExpect(status().isCreated()).andExpect(jsonPath("$.tipo").value("RESGATE"))
                .andExpect(jsonPath("$.pontos").value(100)).andExpect(jsonPath("$.saldoAnterior").value(150))
                .andExpect(jsonPath("$.saldoPosterior").value(50));
        resgatar(t).andExpect(status().isConflict());
        conferirSaldo(t,50,true);
        assertEquals(50L,jdbcTemplate.queryForObject("SELECT saldo_pontos FROM fidelidade WHERE usuario_id=?",Long.class,id));
        for (String acao : List.of("CREDITO","RESGATE")) {
            assertEquals(1,jdbcTemplate.queryForObject("SELECT COUNT(*) FROM auditoria a JOIN movimentacao_fidelidade m ON m.id=a.registro_id JOIN fidelidade f ON f.id=m.fidelidade_id WHERE a.entidade='FIDELIDADE' AND a.acao=? AND m.tipo=? AND a.usuario_id=? AND f.usuario_id=?",Integer.class,acao,acao,id,id));
        }
    }
    // F03, F08: ausência e revogação de consentimento não impedem pagamentos
    @Test void deveRespeitarConsentimento() throws Exception {
        String t = autenticarUsuario(criarUsuarioTeste("CLIENTE"));
        pagar(t,pedido(t,"120.00"),"APROVADO").andExpect(status().isCreated());
        conferirSaldo(t,0,false);
        consentir(t,true);
        pagar(t,pedido(t,"120.00"),"APROVADO").andExpect(status().isCreated());
        consentir(t,false);
        pagar(t,pedido(t,"120.00"),"APROVADO").andExpect(status().isCreated());
        conferirSaldo(t,120,false);
        resgatar(t).andExpect(status().isConflict());
        historico(t).andExpect(status().isOk()).andExpect(jsonPath("$.totalElementos").value(1));
    }
    // F09, F11: verifica isolamento, ordenação e validacao da paginação
    @Test
    void deveIsolarEPaginarHistorico() throws Exception {

        // cria dois clientes independentes
        String a = autenticarUsuario(criarUsuarioTeste("CLIENTE"));
        String b = autenticarUsuario(criarUsuarioTeste("CLIENTE"));

        // gera movimentações de crédito e resgate para o primeiro cliente
        consentir(a, true);

        pagar(a, pedido(a, "120.00"), "APROVADO")
                .andExpect(status().isCreated());

        resgatar(a)
                .andExpect(status().isCreated());

        // garante que o segundo cliente nao tenha acesso aos pontos do primeiro
        conferirSaldo(b, 0, false);

        historico(b)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0));

        // verifica a paginação e a ordenação decrescente do historico
        for (int i = 0; i < 2; i++) {

            mockMvc.perform(get(BASE + "/meu-historico")
                            .header("Authorization", "Bearer " + a)
                            .param("pagina", String.valueOf(i))
                            .param("tamanho", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalPaginas").value(2))
                    .andExpect(jsonPath("$.conteudo.length()").value(1))
                    .andExpect(jsonPath("$.conteudo[0].tipo")
                            .value(i == 0 ? "RESGATE" : "CREDITO"));
        }

        // verifica a rejeicao de parametros invalidos com HTTP 400
        for (String[] parametro : List.of(
                new String[]{"pagina", "-1"},
                new String[]{"tamanho", "0"},
                new String[]{"tamanho", "101"}
        )) {

            mockMvc.perform(get(BASE + "/meu-historico")
                            .header("Authorization", "Bearer " + a)
                            .param(parametro[0], parametro[1]))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.mensagem").isNotEmpty());
        }
    }
    // F10: todos os endpoints exigem JWT e perfil de cliente
    @Test void deveProtegerEndpoints() throws Exception {
        mockMvc.perform(get(BASE+"/meu-saldo")).andExpect(status().isUnauthorized());
        mockMvc.perform(get(BASE+"/meu-historico")).andExpect(status().isUnauthorized());
        mockMvc.perform(post(BASE+"/resgates")).andExpect(status().isUnauthorized());
        for(String perfil: List.of("ADMIN","GERENTE","ATENDENTE")) {
            String t=autenticarUsuario(criarUsuarioTeste(perfil));
            saldo(t).andExpect(status().isForbidden());
            historico(t).andExpect(status().isForbidden());
            resgatar(t).andExpect(status().isForbidden());
        }
    }
    // F12: apenas um resgate pode consumir os mesmos 100 pontos
    @Test void deveSerializarResgates() throws Exception {
        String t=autenticarUsuario(criarUsuarioTeste("CLIENTE"));
        consentir(t,true);
        pagar(t,pedido(t,"100.00"),"APROVADO").andExpect(status().isCreated());
        ExecutorService executor=Executors.newFixedThreadPool(2);
        CountDownLatch inicio=new CountDownLatch(1);
        Callable<Integer> tarefa=()->{
            if(!inicio.await(10,TimeUnit.SECONDS)) throw new IllegalStateException("Tempo de espera excedido");
            return resgatar(t).andReturn().getResponse().getStatus();
        };
        try {
            Future<Integer> a=executor.submit(tarefa), b=executor.submit(tarefa);
            inicio.countDown();
            List<Integer> resultados=new ArrayList<>(List.of(a.get(30,TimeUnit.SECONDS),b.get(30,TimeUnit.SECONDS)));
            Collections.sort(resultados);
            assertEquals(List.of(201,409),resultados);
        } finally {
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(30,TimeUnit.SECONDS));
        }
        conferirSaldo(t,0,true);
        historico(t).andExpect(status().isOk()).andExpect(jsonPath("$.totalElementos").value(2));
    }
    // F14: pedido de atendente não gera pontos mesmo com consentimento
    @Test void deveIgnorarPedidoDeFuncionario() throws Exception {
        String email=criarUsuarioTeste("ATENDENTE"), t=autenticarUsuario(email);
        Long id=buscarUsuarioId(email), u=criarUnidadeTeste();
        jdbcTemplate.update("INSERT INTO usuario_unidade(usuario_id,unidade_id,ativo) VALUES (?,?,TRUE)",id,u);
        consentir(t,true);
        Long p=cadastrarPedidoTeste(t,u,"BALCAO",criarProdutoUnidadeTeste(u,"120.00",50),1);
        pagar(t,p,"APROVADO").andExpect(status().isCreated());
        assertEquals(0,jdbcTemplate.queryForObject("SELECT COUNT(*) FROM fidelidade WHERE usuario_id=?",Integer.class,id));
    }

    // envia uma tentativa de pagamento pela API autenticada
    private ResultActions pagar(String token, Long pedido, String resultado) throws Exception {
        return mockMvc.perform(post("/api/pedidos/{id}/pagamentos", pedido)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"metodo":"PIX","resultadoSimulado":"%s"}
                        """.formatted(resultado)));
    }

    // cria um usuário fictício com o perfil solicitado
    private String criarUsuarioTeste(String perfil) {

        verificarAmbienteDeTestes();

        // gera um e-mail exclusivo para evitar conflitos
        String email = "fidelidade.teste."
                + UUID.randomUUID()
                + "@raizes.local";

        emailsTeste.add(email);

        // armazena a senha utilizando BCrypt
        String senhaHash = passwordEncoder.encode(SENHA_TESTE);

        jdbcTemplate.update(
                """
                INSERT INTO usuario (nome, email, senha_hash, ativo)
                VALUES (?, ?, ?, TRUE)
                """,
                "Usuário Fidelidade Teste",
                email,
                senhaHash
        );

        // recupera o identificador do perfil solicitado
        Long perfilId = jdbcTemplate.queryForObject(
                "SELECT id FROM perfil WHERE nome = ?",
                Long.class,
                perfil
        );

        // associa o usuário ao perfil
        jdbcTemplate.update(
                """
                INSERT INTO usuario_perfil (usuario_id, perfil_id)
                VALUES (?, ?)
                """,
                buscarUsuarioId(email),
                perfilId
        );

        return email;
    }

    // recupera o identificador de um usuário fictício
    private Long buscarUsuarioId(String email) {

        return jdbcTemplate.queryForObject(
                "SELECT id FROM usuario WHERE email = ?",
                Long.class,
                email
        );
    }

    // autentica um usuário pela API e recupera o JWT real
    private String autenticarUsuario(String email) throws Exception {

        String json = """
                {
                    "email": "%s",
                    "senha": "%s"
                }
                """.formatted(email, SENHA_TESTE);

        String resposta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(resposta, "$.token");
    }

    // cria uma unidade fictícia com CNPJ exclusivo
    private Long criarUnidadeTeste() {

        verificarAmbienteDeTestes();

        String cnpj;

        // evita conflitos com unidades já existentes
        do {

            cnpj = String.valueOf(
                    ThreadLocalRandom.current().nextLong(
                            10_000_000_000_000L,
                            100_000_000_000_000L
                    )
            );

        } while (jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM unidade WHERE cnpj = ?",
                Integer.class,
                cnpj
        ) > 0);

        cnpjsTeste.add(cnpj);

        // cadastra a unidade utilizada pelo cenário de teste
        jdbcTemplate.update(
                """
                INSERT INTO unidade (
                    nome, cnpj, cep, logradouro, numero,
                    bairro, cidade, estado, ativa
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, TRUE)
                """,
                "Unidade Fidelidade Teste",
                cnpj,
                "50000000",
                "Rua de Teste",
                "100",
                "Centro",
                "Recife",
                "PE"
        );

        return jdbcTemplate.queryForObject(
                "SELECT id FROM unidade WHERE cnpj = ?",
                Long.class,
                cnpj
        );
    }

    // cria uma categoria, um produto e sua associação com a unidade
    private Long criarProdutoUnidadeTeste(
            Long unidadeId,
            String preco,
            int estoque
    ) {

        verificarAmbienteDeTestes();

        // gera um nome exclusivo para identificar os dados de teste
        String nomeCategoria = "Fidelidade " + UUID.randomUUID();

        categoriasTeste.add(nomeCategoria);

        jdbcTemplate.update(
                """
                INSERT INTO categoria (nome, ativa)
                VALUES (?, TRUE)
                """,
                nomeCategoria
        );

        Long categoriaId = jdbcTemplate.queryForObject(
                "SELECT id FROM categoria WHERE nome = ?",
                Long.class,
                nomeCategoria
        );

        // cadastra um produto ativo
        jdbcTemplate.update(
                """
                INSERT INTO produto (categoria_id, nome, ativo)
                VALUES (?, ?, TRUE)
                """,
                categoriaId,
                "Produto Fidelidade Teste"
        );

        Long produtoId = jdbcTemplate.queryForObject(
                "SELECT id FROM produto WHERE categoria_id = ?",
                Long.class,
                categoriaId
        );

        // define o preço, estoque e disponibilidade comercial
        jdbcTemplate.update(
                """
                INSERT INTO produto_unidade (
                    produto_id, unidade_id, preco, estoque, disponivel
                )
                VALUES (?, ?, ?, ?, TRUE)
                """,
                produtoId,
                unidadeId,
                new BigDecimal(preco),
                estoque
        );

        return jdbcTemplate.queryForObject(
                """
                SELECT id FROM produto_unidade
                WHERE produto_id = ? AND unidade_id = ?
                """,
                Long.class,
                produtoId,
                unidadeId
        );
    }

    // monta o JSON de um item do pedido
    private String criarJsonItem(
            Long produtoUnidadeId,
            int quantidade
    ) {

        return """
                {
                    "produtoUnidadeId": %d,
                    "quantidade": %d
                }
                """.formatted(produtoUnidadeId, quantidade);
    }

    // monta o JSON completo de um pedido
    private String criarJsonPedido(
            Long unidadeId,
            String canalPedido,
            String itens
    ) {

        return """
                {
                    "unidadeId": %d,
                    "canalPedido": "%s",
                    "itens": [%s]
                }
                """.formatted(unidadeId, canalPedido, itens);
    }

    // cadastra um pedido pela API e retorna seu identificador
    private Long cadastrarPedidoTeste(
            String token,
            Long unidadeId,
            String canalPedido,
            Long produtoUnidadeId,
            int quantidade
    ) throws Exception {

        String json = criarJsonPedido(
                unidadeId,
                canalPedido,
                criarJsonItem(produtoUnidadeId, quantidade)
        );

        String resposta = mockMvc.perform(post("/api/pedidos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.canalPedido").value(canalPedido))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number identificador = JsonPath.read(resposta, "$.id");

        return identificador.longValue();
    }

    // consulta o saldo atual de um produto na unidade
    private Integer consultarEstoque(Long produtoUnidadeId) {

        return jdbcTemplate.queryForObject(
                "SELECT estoque FROM produto_unidade WHERE id = ?",
                Integer.class,
                produtoUnidadeId
        );
    }

    // contabiliza os pedidos existentes em uma unidade de teste
    private Integer contarPedidos(Long unidadeId) {

        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pedido WHERE unidade_id = ?",
                Integer.class,
                unidadeId
        );
    }

    // remove exclusivamente os registros criados durante cada teste
    @AfterEach
    void limparDadosDeTeste() {

        verificarAmbienteDeTestes();

        // remove os registros dependentes dos pedidos
        for (String cnpj : cnpjsTeste) {
            // remove créditos vinculados aos pedidos fictícios
            jdbcTemplate.update("DELETE m FROM movimentacao_fidelidade m JOIN pedido p ON p.id=m.pedido_id JOIN unidade u ON u.id=p.unidade_id WHERE u.cnpj=?", cnpj);

            // remove movimentações eventualmente associadas aos pedidos
            jdbcTemplate.update(
                    """
                    DELETE me FROM movimentacao_estoque me
                    INNER JOIN pedido p ON p.id = me.pedido_id
                    INNER JOIN unidade u ON u.id = p.unidade_id
                    WHERE u.cnpj = ?
                    """,
                    cnpj
            );

            // remove as tentativas de pagamento antes dos pedidos
            jdbcTemplate.update("""
                    DELETE pg FROM pagamento pg
                    INNER JOIN pedido p ON p.id = pg.pedido_id
                    INNER JOIN unidade u ON u.id = p.unidade_id
                    WHERE u.cnpj = ?
                    """, cnpj);

            // remove os itens antes de excluir seus pedidos
            jdbcTemplate.update(
                    """
                    DELETE ip FROM item_pedido ip
                    INNER JOIN pedido p ON p.id = ip.pedido_id
                    INNER JOIN unidade u ON u.id = p.unidade_id
                    WHERE u.cnpj = ?
                    """,
                    cnpj
            );

            // remove os pedidos da unidade fictícia
            jdbcTemplate.update(
                    """
                    DELETE p FROM pedido p
                    INNER JOIN unidade u ON u.id = p.unidade_id
                    WHERE u.cnpj = ?
                    """,
                    cnpj
            );
        }

        // remove os produtos e categorias criados durante os testes
        for (String categoria : categoriasTeste) {

            // remove movimentações associadas aos produtos fictícios
            jdbcTemplate.update(
                    """
                    DELETE me FROM movimentacao_estoque me
                    INNER JOIN produto_unidade pu
                        ON pu.id = me.produto_unidade_id
                    INNER JOIN produto p ON p.id = pu.produto_id
                    INNER JOIN categoria c ON c.id = p.categoria_id
                    WHERE c.nome = ?
                    """,
                    categoria
            );

            // remove as associações entre produtos e unidades
            jdbcTemplate.update(
                    """
                    DELETE pu FROM produto_unidade pu
                    INNER JOIN produto p ON p.id = pu.produto_id
                    INNER JOIN categoria c ON c.id = p.categoria_id
                    WHERE c.nome = ?
                    """,
                    categoria
            );

            // remove os produtos fictícios
            jdbcTemplate.update(
                    """
                    DELETE p FROM produto p
                    INNER JOIN categoria c ON c.id = p.categoria_id
                    WHERE c.nome = ?
                    """,
                    categoria
            );

            // remove a categoria fictícia
            jdbcTemplate.update(
                    "DELETE FROM categoria WHERE nome = ?",
                    categoria
            );
        }

        // remove os usuários e seus relacionamentos
        for (String email : emailsTeste) {
            // remove o histórico e a conta antes do usuário fictício
            jdbcTemplate.update("DELETE m FROM movimentacao_fidelidade m JOIN fidelidade f ON f.id=m.fidelidade_id JOIN usuario u ON u.id=f.usuario_id WHERE u.email=?", email);
            jdbcTemplate.update("DELETE f FROM fidelidade f JOIN usuario u ON u.id=f.usuario_id WHERE u.email=?", email);
            // remove somente eventos associados ao usuário fictício
            jdbcTemplate.update("""
                    DELETE a FROM auditoria a
                    JOIN usuario u ON u.id = a.usuario_id
                    WHERE u.email = ?
                    """, email);

            // remove os consentimentos do usuário fictício
            jdbcTemplate.update("DELETE c FROM consentimento c JOIN usuario u ON u.id=c.usuario_id WHERE u.email=?", email);

            // remove os vínculos com as unidades
            jdbcTemplate.update(
                    """
                    DELETE uu FROM usuario_unidade uu
                    INNER JOIN usuario u ON u.id = uu.usuario_id
                    WHERE u.email = ?
                    """,
                    email
            );

            // remove as associações com os perfis
            jdbcTemplate.update(
                    """
                    DELETE up FROM usuario_perfil up
                    INNER JOIN usuario u ON u.id = up.usuario_id
                    WHERE u.email = ?
                    """,
                    email
            );

            // remove o usuário fictício
            jdbcTemplate.update(
                    "DELETE FROM usuario WHERE email = ?",
                    email
            );
        }

        // remove as unidades após excluir seus relacionamentos
        for (String cnpj : cnpjsTeste) {

            jdbcTemplate.update(
                    "DELETE FROM unidade WHERE cnpj = ?",
                    cnpj
            );
        }

        // limpa as listas auxiliares utilizadas pelo teste
        emailsTeste.clear();
        cnpjsTeste.clear();
        categoriasTeste.clear();
    }
}