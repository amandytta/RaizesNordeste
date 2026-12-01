package br.com.raizesnordeste.raizesnordeste.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// carrega o contexto completo da aplicação
@SpringBootTest

// permite consultar a documentação utilizando o MockMvc
@AutoConfigureMockMvc

// utiliza exclusivamente as configurações do ambiente de testes
@ActiveProfiles("test")
class OpenApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // impede a execução dos testes em um banco inadequado
    @BeforeEach
    void verificarAmbienteDeTestes() {

        assertEquals(
                "raizes_nordeste_test",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()", String.class),
                "Operação interrompida: banco de dados incorreto."
        );

        assertEquals(
                "raizes_test@localhost",
                jdbcTemplate.queryForObject(
                        "SELECT CURRENT_USER()", String.class),
                "Operação interrompida: usuário MySQL incorreto."
        );
    }

    // recupera a documentação gerada pela aplicação
    // não utiliza arquivos JSON estáticos ou previamente exportados
    private String consultarDocumentacao() throws Exception {

        return mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    // OPENAPI01: verifica a disponibilidade e identificação da API
    @Test
    void deveDisponibilizarDocumentacaoOpenApi() throws Exception {

        String documento = consultarDocumentacao();

        String versaoOpenApi = JsonPath.read(
                documento, "$.openapi");

        String titulo = JsonPath.read(
                documento, "$.info.title");

        String versaoApi = JsonPath.read(
                documento, "$.info.version");

        assertTrue(versaoOpenApi.startsWith("3."));
        assertEquals("Raízes do Nordeste - API REST", titulo);
        assertEquals("1.0.0", versaoApi);
    }

    // OPENAPI02: verifica a documentação da autenticação JWT
    @Test
    void deveDocumentarAutenticacaoJwt() throws Exception {

        String documento = consultarDocumentacao();

        Map<String, Map<String, Object>> esquemas =
                JsonPath.read(
                        documento,
                        "$.components.securitySchemes"
                );

        // identifica o esquema Bearer sem depender do seu nome
        String nomeEsquema = esquemas.entrySet().stream()
                .filter(entrada ->
                        "http".equals(entrada.getValue().get("type"))
                                && "bearer".equalsIgnoreCase(
                                String.valueOf(
                                        entrada.getValue().get("scheme")
                                )
                        )
                )
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Esquema Bearer não documentado."
                ));

        assertEquals(
                "JWT",
                esquemas.get(nomeEsquema).get("bearerFormat")
        );

        Map<String, Object> raiz = JsonPath.read(documento, "$");

        Map<String, Object> login = JsonPath.read(
                documento,
                "$.paths['/api/auth/login'].post"
        );

        Map<String, Object> produtos = JsonPath.read(
                documento,
                "$.paths['/api/produtos'].get"
        );

        Map<String, Object> auditorias = JsonPath.read(
                documento,
                "$.paths['/api/auditorias'].get"
        );

        // verifica operações públicas e protegidas,
        // considerando também a segurança global do OpenAPI
        assertFalse(exigeJwt(login, raiz, nomeEsquema));
        assertFalse(exigeJwt(produtos, raiz, nomeEsquema));
        assertTrue(exigeJwt(auditorias, raiz, nomeEsquema));
    }

    // verifica a segurança efetiva documentada para uma operação
    private boolean exigeJwt(
            Map<String, Object> operacao,
            Map<String, Object> raiz,
            String nomeEsquema
    ) {

        Object seguranca = operacao.containsKey("security")
                ? operacao.get("security")
                : raiz.get("security");

        if (!(seguranca instanceof List<?> requisitos)
                || requisitos.isEmpty()) {
            return false;
        }

        // cada alternativa deve exigir o esquema JWT
        return requisitos.stream().allMatch(
                requisito -> requisito instanceof Map<?, ?> mapa
                        && mapa.containsKey(nomeEsquema)
        );
    }

    // OPENAPI03: verifica as principais operações e respostas HTTP
    @Test
    void deveDocumentarOperacoesPrincipais() throws Exception {

        String documento = consultarDocumentacao();

        Map<String, Object> login = JsonPath.read(
                documento,
                "$.paths['/api/auth/login'].post.responses"
        );

        assertTrue(login.containsKey("200"));
        assertTrue(login.containsKey("400"));
        assertTrue(login.containsKey("401"));

        Map<String, Object> pedidos = JsonPath.read(
                documento,
                "$.paths['/api/pedidos'].post.responses"
        );

        assertTrue(pedidos.containsKey("201"));
        assertTrue(pedidos.containsKey("400"));
        assertTrue(pedidos.containsKey("401"));
        assertTrue(pedidos.containsKey("409"));

        Map<String, Object> auditorias = JsonPath.read(
                documento,
                "$.paths['/api/auditorias'].get.responses"
        );

        assertTrue(auditorias.containsKey("200"));
        assertTrue(auditorias.containsKey("401"));
        assertTrue(auditorias.containsKey("403"));

        Map<String, Map<String, Object>> caminhos =
                JsonPath.read(documento, "$.paths");

        Set<String> metodosHttp = Set.of(
                "get", "post", "put", "patch",
                "delete", "head", "options", "trace"
        );

        // contabiliza somente operações HTTP documentadas
        long quantidadeOperacoes = caminhos.values().stream()
                .flatMap(item -> item.keySet().stream())
                .filter(metodosHttp::contains)
                .count();

        // protege contra a remoção acidental de operações
        assertTrue(
                quantidadeOperacoes >= 45,
                "A documentação possui menos operações que o esperado."
        );
    }

    // OPENAPI04: verifica os exemplos de erro e o formato JSON
    @Test
    void devePadronizarExemplosDeErro() throws Exception {

        String documento = consultarDocumentacao();

        Map<String, Map<String, Object>> caminhos =
                JsonPath.read(documento, "$.paths");

        Set<String> metodosHttp = Set.of(
                "get", "post", "put", "patch",
                "delete", "head", "options", "trace"
        );

        Set<String> codigosErro = Set.of(
                "400", "401", "403", "404", "409"
        );

        int exemplosVerificados = 0;

        // percorre todas as operações documentadas
        for (var caminho : caminhos.entrySet()) {

            for (var metodo : caminho.getValue().entrySet()) {

                if (!metodosHttp.contains(metodo.getKey())) {
                    continue;
                }

                if (!(metodo.getValue() instanceof Map<?, ?> operacao)) {
                    continue;
                }

                if (!(operacao.get("responses")
                        instanceof Map<?, ?> respostas)) {
                    continue;
                }

                // verifica as respostas de cada operação
                for (var resposta : respostas.entrySet()) {

                    String codigo = String.valueOf(resposta.getKey());

                    if (!(resposta.getValue()
                            instanceof Map<?, ?> dadosResposta)) {
                        continue;
                    }

                    // preserva respostas sem corpo, como HTTP 204
                    if (!(dadosResposta.get("content")
                            instanceof Map<?, ?> conteudo)) {

                        assertFalse(
                                codigosErro.contains(codigo),
                                "Resposta de erro sem corpo documentado."
                        );

                        continue;
                    }

                    String identificacao = metodo.getKey()
                            + " " + caminho.getKey()
                            + " HTTP " + codigo;

                    // verifica a padronização do formato das respostas
                    assertFalse(
                            conteudo.containsKey("*/*"),
                            identificacao
                    );

                    assertTrue(
                            conteudo.containsKey("application/json"),
                            identificacao
                    );

                    if (!codigosErro.contains(codigo)) {
                        continue;
                    }

                    Map<?, ?> formatoJson =
                            (Map<?, ?>) conteudo.get("application/json");

                    Map<?, ?> exemplos =
                            (Map<?, ?>) formatoJson.get("examples");

                    assertNotNull(exemplos, identificacao);

                    Map<?, ?> exemplo =
                            (Map<?, ?>) exemplos.get("erro");

                    assertNotNull(exemplo, identificacao);

                    Map<?, ?> valor =
                            (Map<?, ?>) exemplo.get("value");

                    assertNotNull(valor, identificacao);

                    // confirma que o exemplo corresponde ao código HTTP
                    assertEquals(
                            Integer.parseInt(codigo),
                            ((Number) valor.get("status")).intValue(),
                            identificacao
                    );

                    // substitui parâmetros de caminho por IDs fictícios
                    String caminhoEsperado = caminho.getKey()
                            .replaceAll("\\{[^}]+}", "1");

                    assertEquals(
                            caminhoEsperado,
                            valor.get("caminho"),
                            identificacao
                    );

                    // verifica os demais campos do contrato de erro
                    assertNotNull(valor.get("timestamp"));
                    assertNotNull(valor.get("erro"));
                    assertNotNull(valor.get("mensagem"));

                    exemplosVerificados++;
                }
            }
        }

        // impede que o teste seja aprovado sem verificar exemplos
        assertTrue(exemplosVerificados > 0);
    }

    // OPENAPI05: verifica os limites documentados da paginação
    @Test
    void deveDocumentarLimitesDePaginacao() throws Exception {

        String documento = consultarDocumentacao();

        List<Map<String, Object>> parametros = JsonPath.read(
                documento,
                "$.paths['/api/produtos'].get.parameters"
        );

        Map<?, ?> pagina = buscarEsquemaParametro(
                parametros, "pagina");

        Map<?, ?> tamanho = buscarEsquemaParametro(
                parametros, "tamanho");

        // verifica a página inicial e o valor padrão
        assertEquals(
                0, ((Number) pagina.get("minimum")).intValue());

        assertEquals(
                0, ((Number) pagina.get("default")).intValue());

        // verifica os limites e o tamanho padrão da página
        assertEquals(
                1, ((Number) tamanho.get("minimum")).intValue());

        assertEquals(
                100, ((Number) tamanho.get("maximum")).intValue());

        assertEquals(
                20, ((Number) tamanho.get("default")).intValue());
    }

    // recupera o esquema de um parâmetro de consulta
    private Map<?, ?> buscarEsquemaParametro(
            List<Map<String, Object>> parametros,
            String nome
    ) {

        return parametros.stream()
                .filter(parametro ->
                        nome.equals(parametro.get("name"))
                                && "query".equals(parametro.get("in")))
                .map(parametro -> (Map<?, ?>) parametro.get("schema"))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Parâmetro não documentado: " + nome
                ));
    }

    // OPENAPI06: verifica as restrições dos DTOs de entrada
    @Test
    void deveDocumentarRestricoesDosDtos() throws Exception {

        String documento = consultarDocumentacao();

        Map<String, Object> itens = JsonPath.read(
                documento,
                "$.components.schemas.PedidoRequestDTO.properties.itens"
        );

        // verifica a quantidade mínima e máxima de itens por pedido
        assertEquals(
                1, ((Number) itens.get("minItems")).intValue());

        assertEquals(
                100, ((Number) itens.get("maxItems")).intValue());

        List<String> tiposMovimentacao = JsonPath.read(
                documento,
                "$.components.schemas.MovimentacaoEstoqueRequestDTO"
                        + ".properties.tipo.enum"
        );

        // somente entradas e saídas são permitidas no registro manual
        assertEquals(
                Set.of("ENTRADA", "SAIDA"),
                Set.copyOf(tiposMovimentacao)
        );

        List<String> statusPedido = JsonPath.read(
                documento,
                "$.components.schemas.PedidoStatusRequestDTO"
                        + ".properties.status.enum"
        );

        // verifica os destinos permitidos no fluxo operacional
        assertEquals(
                Set.of("EM_PREPARO", "PRONTO", "CONCLUIDO"),
                Set.copyOf(statusPedido)
        );
    }
}