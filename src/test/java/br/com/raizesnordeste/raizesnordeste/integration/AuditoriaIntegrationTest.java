package br.com.raizesnordeste.raizesnordeste.integration;

import com.jayway.jsonpath.JsonPath;
import br.com.raizesnordeste.raizesnordeste.service.AuditoriaService;
import br.com.raizesnordeste.raizesnordeste.repository.UsuarioRepository;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.Map;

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

// valida os eventos de auditoria utilizando a API e o banco de testes
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuditoriaIntegrationTest {

    // senha utilizada exclusivamente pelos usuários fictícios dos testes
    private static final String SENHA_TESTE = "SenhaAuditoria@2026!";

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

    private static final String BASE = "/api/auditorias";
    @Autowired private AuditoriaService auditoriaService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private TransactionTemplate transactionTemplate;

    // recupera o evento persistido, exigindo exatamente um resultado
    private Long evento(Long ator, String acao, String entidade, Long registro) {
        return jdbcTemplate.queryForObject("""
                SELECT id FROM auditoria WHERE usuario_id=? AND acao=? AND entidade=? AND registro_id=?
                """, Long.class, ator, acao, entidade, registro);
    }

    // conta somente os eventos do usuário fictício
    private int contarEventos(Long ator) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM auditoria WHERE usuario_id=?", Integer.class, ator);
    }

    // consulta a auditoria pela API real
    private ResultActions consultar(String token, Long id) throws Exception {
        return mockMvc.perform(get(BASE + "/{id}", id).header("Authorization", "Bearer " + token));
    }

    // registra uma decisão de consentimento pela API
    private ResultActions consentir(String token, boolean concedido) throws Exception {
        return mockMvc.perform(post("/api/consentimentos").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"finalidade":"MARKETING","versaoTermo":"1.0","concedido":%s,"origem":"WEB"}
                """.formatted(concedido)));
    }

    // extrai o identificador retornado por uma operação bem-sucedida
    private Long idCriado(ResultActions resultado) throws Exception {
        Number id = JsonPath.read(resultado.andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    // teste 1: verifica cadastro público e administrativo, autoria e ausência de credenciais
    @Test
    void deveAuditarCadastrosSemExporCredenciais() throws Exception {
        String admin = criarUsuarioTeste("ADMIN");
        String token = autenticarUsuario(admin);
        String cliente = "auditoria.teste." + UUID.randomUUID() + "@raizes.local";
        String funcionario = "auditoria.teste." + UUID.randomUUID() + "@raizes.local";
        emailsTeste.add(cliente);
        emailsTeste.add(funcionario);
        Long clienteId = idCriado(mockMvc.perform(post("/api/usuarios/cadastro")
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Cliente Auditoria","email":"%s","senha":"%s"}
                """.formatted(cliente, SENHA_TESTE))));
        Long funcionarioId = idCriado(mockMvc.perform(post("/api/usuarios/funcionarios")
                .header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Funcionario Auditoria","email":"%s","senha":"%s","perfil":"ATENDENTE"}
                """.formatted(funcionario, SENHA_TESTE))));
        Long adminId = buscarUsuarioId(admin);
        consultar(token, evento(clienteId,"CADASTRAR_CLIENTE","USUARIO",clienteId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.usuarioId").value(clienteId));
        String resposta = consultar(token, evento(adminId,"CADASTRAR_FUNCIONARIO","USUARIO",funcionarioId))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
                .andExpect(jsonPath("$.usuarioId").value(adminId))
                .andExpect(jsonPath("$.registroId").value(funcionarioId))
                .andExpect(jsonPath("$.detalhes.perfil").value("ATENDENTE"))
                .andExpect(jsonPath("$.dataEvento").exists())
                .andExpect(jsonPath("$.detalhes.senha").doesNotExist())
                .andExpect(jsonPath("$.detalhes.senhaHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        assertFalse(resposta.contains(SENHA_TESTE));
        assertFalse(resposta.contains(token));
        assertFalse(resposta.contains(funcionario));
    }

    // teste 2: verifica histórico, paginação, filtros e rejeição de decisões duplicadas
    @Test
    void deveConsultarEventosDeConsentimento() throws Exception {
        String cliente = criarUsuarioTeste("CLIENTE");
        Long ator = buscarUsuarioId(cliente);
        String token = autenticarUsuario(cliente);
        String admin = autenticarUsuario(criarUsuarioTeste("ADMIN"));
        Long primeiro = idCriado(consentir(token,true));
        Long segundo = idCriado(consentir(token,false));
        consentir(token,false).andExpect(status().isConflict());
        assertEquals(2, contarEventos(ator));
        Long evento1 = evento(ator,"REGISTRAR","CONSENTIMENTO",primeiro);
        Long evento2 = evento(ator,"REGISTRAR","CONSENTIMENTO",segundo);
        for (int pagina = 0; pagina < 2; pagina++) {
            mockMvc.perform(get(BASE).header("Authorization","Bearer " + admin)
                    .param("usuarioId",ator.toString()).param("pagina",String.valueOf(pagina)).param("tamanho","1"))
                    .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
                    .andExpect(jsonPath("$.totalElementos").value(2))
                    .andExpect(jsonPath("$.totalPaginas").value(2))
                    .andExpect(jsonPath("$.pagina").value(pagina))
                    .andExpect(jsonPath("$.conteudo.length()").value(1))
                    .andExpect(jsonPath("$.conteudo[0].id").value(pagina == 0 ? evento2 : evento1));
        }
        mockMvc.perform(get(BASE).header("Authorization","Bearer " + admin)
                .param("entidade","consentimento").param("registroId",segundo.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.conteudo[0].detalhes.concedido").value(false))
                .andExpect(jsonPath("$.conteudo[0].detalhes.finalidade").value("MARKETING"));
        mockMvc.perform(get(BASE).header("Authorization","Bearer " + admin).param("acao","registrar"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.conteudo[?(@.id == " + evento2 + ")]").isNotEmpty());
        mockMvc.perform(get(BASE).header("Authorization","Bearer " + admin).param("entidade","CONSENTIMENTO"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.conteudo[?(@.id == " + evento2 + ")]").isNotEmpty());
        mockMvc.perform(get(BASE).header("Authorization","Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.conteudo[?(@.id == " + evento2 + ")]").isNotEmpty());
    }

    // teste 3: restringe consultas e impede alterações mesmo por administradores
    @Test
    void deveProtegerEndpoints() throws Exception {
        String admin = autenticarUsuario(criarUsuarioTeste("ADMIN"));
        String cliente = criarUsuarioTeste("CLIENTE");
        Long ator = buscarUsuarioId(cliente);
        Long registro = idCriado(consentir(autenticarUsuario(cliente),true));
        Long id = evento(ator,"REGISTRAR","CONSENTIMENTO",registro);
        mockMvc.perform(get(BASE)).andExpect(status().isUnauthorized());
        mockMvc.perform(get(BASE+"/{id}",id)).andExpect(status().isUnauthorized());
        for (String perfil : List.of("CLIENTE","ATENDENTE","GERENTE")) {
            String token = autenticarUsuario(criarUsuarioTeste(perfil));
            mockMvc.perform(get(BASE).header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
            consultar(token,id).andExpect(status().isForbidden());
        }
        mockMvc.perform(post(BASE).header("Authorization","Bearer "+admin)).andExpect(status().isForbidden());
        mockMvc.perform(put(BASE+"/{id}",id).header("Authorization","Bearer "+admin)).andExpect(status().isForbidden());
        mockMvc.perform(patch(BASE+"/{id}",id).header("Authorization","Bearer "+admin)).andExpect(status().isForbidden());
        mockMvc.perform(delete(BASE+"/{id}",id).header("Authorization","Bearer "+admin)).andExpect(status().isForbidden());
        consultar(admin,id).andExpect(status().isOk());
        consultar(admin,Long.MAX_VALUE).andExpect(status().isNotFound());
        assertEquals(1,contarEventos(ator));
    }

    // teste 4: valida os erros de paginacao e as restricoes dos filtros
    @Test
    void deveRejeitarParametrosInvalidos() throws Exception {

        // autentica um administrador para consultar a auditoria
        String admin = autenticarUsuario(
                criarUsuarioTeste("ADMIN")
        );

        // parametros invalidos de paginacao devem retornar HTTP 400
        for (String[] parametro : List.of(
                new String[]{"pagina", "-1"},
                new String[]{"tamanho", "0"},
                new String[]{"tamanho", "101"}
        )) {

            mockMvc.perform(get(BASE)
                            .header("Authorization", "Bearer " + admin)
                            .param(parametro[0], parametro[1]))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.mensagem").isNotEmpty());
        }

        // preserva o contrato atual de rejeicao dos filtros invalidos
        for (String[] filtro : List.of(
                new String[]{"registroId", "1"},
                new String[]{"usuarioId", "0"},
                new String[]{"entidade", "!"}
        )) {

            mockMvc.perform(get(BASE)
                            .header("Authorization", "Bearer " + admin)
                            .param(filtro[0], filtro[1]))
                    .andExpect(status().isConflict());
        }

        // rejeita combinacoes de filtros nao suportadas
        mockMvc.perform(get(BASE)
                        .header("Authorization", "Bearer " + admin)
                        .param("entidade", "USUARIO")
                        .param("acao", "REGISTRAR"))
                .andExpect(status().isConflict());
    }

    // teste 5: verifica a auditoria de pedidos, pagamentos e operações rejeitadas
    @Test
    void deveAuditarPedidoEPagamento() throws Exception {
        String cliente = criarUsuarioTeste("CLIENTE");
        Long ator = buscarUsuarioId(cliente);
        String token = autenticarUsuario(cliente);
        Long unidade = criarUnidadeTeste();
        Long produto = criarProdutoUnidadeTeste(unidade,"15.00",50);
        Long pedido = cadastrarPedidoTeste(token,unidade,"APP",produto,2);
        evento(ator,"CADASTRAR","PEDIDO",pedido);
        Long recusado = idCriado(pagar(token,pedido,"RECUSADO"));
        evento(ator,"RECUSAR","PAGAMENTO",recusado);
        Long aprovado = idCriado(pagar(token,pedido,"APROVADO"));
        evento(ator,"APROVAR","PAGAMENTO",aprovado);
        pagar(token,pedido,"APROVADO").andExpect(status().isConflict());
        assertEquals(3,contarEventos(ator));
        assertEquals(48,consultarEstoque(produto));
    }

    // teste 6: força rollback após registrar o evento para verificar a atomicidade real
    @Test
    void deveReverterAuditoriaComTransacaoOriginal() {
        String email = criarUsuarioTeste("CLIENTE");
        Long ator = buscarUsuarioId(email);
        transactionTemplate.executeWithoutResult(transacao -> {
            auditoriaService.registrar(usuarioRepository.findByEmail(email).orElseThrow(),
                    "TESTE_ROLLBACK","USUARIO",ator,Map.of("teste",true));
            assertEquals(1,contarEventos(ator));
            transacao.setRollbackOnly();
        });
        assertEquals(0,contarEventos(ator));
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
        String email = "auditoria.teste."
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
                "Usuário Auditoria Teste",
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
                "Unidade Auditoria Teste",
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
        String nomeCategoria = "Auditoria " + UUID.randomUUID();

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
                "Produto Auditoria Teste"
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