package br.com.raizesnordeste.raizesnordeste.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


// valida os contratos HTTP e as consultas reais do catálogo no MySQL
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
// os dados fictícios são revertidos automaticamente ao final de cada teste síncrono
@Transactional
class CatalogoIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private PasswordEncoder passwordEncoder;
    private static final String SENHA = "CatalogoTeste@2026!";

    // impede a preparação de dados fora do ambiente exclusivo de testes
    @BeforeEach
    void verificarAmbiente() {
        assertEquals("raizes_nordeste_test", jdbcTemplate.queryForObject("SELECT DATABASE()", String.class));
        assertEquals("raizes_test@localhost", jdbcTemplate.queryForObject("SELECT CURRENT_USER()", String.class));
    }

    // cria uma categoria identificada por nome exclusivo
    private long categoria() {
        String nome = "Catalogo " + UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO categoria (nome, ativa) VALUES (?, TRUE)", nome);
        return jdbcTemplate.queryForObject("SELECT id FROM categoria WHERE nome = ?", Long.class, nome);
    }

    // cria um produto com a situação desejada
    private long produto(boolean ativo) {
        long categoria = categoria();
        jdbcTemplate.update("INSERT INTO produto (categoria_id, nome, ativo) VALUES (?, ?, ?)", categoria, "Produto teste", ativo);
        return jdbcTemplate.queryForObject("SELECT id FROM produto WHERE categoria_id = ?", Long.class, categoria);
    }

    // cria uma unidade ativa com CNPJ exclusivo
    private long unidade() {
        String cnpj;
        do {
            cnpj = String.valueOf(ThreadLocalRandom.current().nextLong(10000000000000L, 100000000000000L));
        } while (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM unidade WHERE cnpj = ?", Integer.class, cnpj) > 0);
        jdbcTemplate.update("""
                INSERT INTO unidade (nome, cnpj, cep, logradouro, numero, bairro, cidade, estado, ativa)
                VALUES (?, ?, '50000000', 'Rua Teste', '100', 'Centro', 'Recife', 'PE', TRUE)
                """, "Unidade catálogo teste", cnpj);
        return jdbcTemplate.queryForObject("SELECT id FROM unidade WHERE cnpj = ?", Long.class, cnpj);
    }

    // permite variar disponibilidade, atividade e estoque de cada associação
    private long associacao(long unidade, boolean ativo, boolean disponivel, int estoque) {
        long produto = produto(ativo);
        jdbcTemplate.update("INSERT INTO produto_unidade (produto_id, unidade_id, preco, estoque, disponivel) VALUES (?, ?, 15.00, ?, ?)", produto, unidade, estoque, disponivel);
        return jdbcTemplate.queryForObject("SELECT id FROM produto_unidade WHERE produto_id = ? AND unidade_id = ?", Long.class, produto, unidade);
    }

    // autentica um usuário fictício pelo endpoint real de login
    private String token(String perfil) throws Exception {
        String email = "catalogo.teste." + UUID.randomUUID() + "@raizes.local";
        jdbcTemplate.update("INSERT INTO usuario (nome, email, senha_hash, ativo) VALUES (?, ?, ?, TRUE)", "Usuario teste", email, passwordEncoder.encode(SENHA));
        jdbcTemplate.update("INSERT INTO usuario_perfil (usuario_id, perfil_id) SELECT u.id, p.id FROM usuario u CROSS JOIN perfil p WHERE u.email = ? AND p.nome = ?", email, perfil);
        String resposta = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","senha":"%s"}
                        """.formatted(email, SENHA)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    // monta uma consulta pública ou autenticada, conforme o recurso
    private MockHttpServletRequestBuilder consulta(String rota, String token) {
        var requisicao = get(rota);
        if (token != null) requisicao.header("Authorization", "Bearer " + token);
        return requisicao;
    }

    // compara duas páginas com a ordenação real do banco, sem presumir banco vazio
    private void conferirListagem(String rota, String tabela, String token) throws Exception {
        List<Long> ids = jdbcTemplate.queryForList("SELECT id FROM " + tabela + " ORDER BY id", Long.class);
        for (int pagina = 0; pagina < 2; pagina++) {
            mockMvc.perform(consulta(rota, token).param("pagina", String.valueOf(pagina)).param("tamanho", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.conteudo.length()").value(1))
                    .andExpect(jsonPath("$.conteudo[0].id").value(ids.get(pagina)))
                    .andExpect(jsonPath("$.pagina").value(pagina))
                    .andExpect(jsonPath("$.tamanho").value(1))
                    .andExpect(jsonPath("$.totalElementos").value(ids.size()))
                    .andExpect(jsonPath("$.totalPaginas").value(ids.size()))
                    .andExpect(jsonPath("$.primeira").value(pagina == 0))
                    .andExpect(jsonPath("$.ultima").value(pagina == ids.size() - 1));
        }
        // uma página além do último registro deve retornar conteúdo vazio
        mockMvc.perform(consulta(rota, token).param("pagina", String.valueOf(ids.size())).param("tamanho", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.conteudo").isEmpty());
    }

    // CAT01: categorias públicas paginadas
    @Test void devePaginarCategorias() throws Exception {
        categoria(); categoria();
        conferirListagem("/api/categorias", "categoria", null);
    }
    // CAT02: produtos públicos paginados
    @Test void devePaginarProdutos() throws Exception {
        produto(true); produto(true);
        conferirListagem("/api/produtos", "produto", null);
    }
    // CAT03: unidades públicas paginadas
    @Test void devePaginarUnidades() throws Exception {
        unidade(); unidade();
        conferirListagem("/api/unidades", "unidade", null);
    }
    // CAT04: listagem administrativa paginada
    @Test void devePaginarProdutosUnidades() throws Exception {
        long u = unidade();
        associacao(u, true, true, 10); associacao(u, true, false, 0);
        conferirListagem("/api/produtos-unidades", "produto_unidade", token("ADMIN"));
    }
    // CAT05: os filtros devem ser aplicados antes da paginação, inclusive no total
    @Test void deveFiltrarCardapioAntesDePaginar() throws Exception {
        long u = unidade();
        associacao(u, false, true, 10);
        long a = associacao(u, true, true, 0);
        associacao(u, true, false, 10);
        long b = associacao(u, true, true, 10);
        associacao(unidade(), true, true, 10);
        for (int pagina = 0; pagina < 2; pagina++) {
            mockMvc.perform(get("/api/produtos-unidades/cardapio/{id}", u).param("pagina", String.valueOf(pagina)).param("tamanho", "1"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.totalElementos").value(2))
                    .andExpect(jsonPath("$.totalPaginas").value(2)).andExpect(jsonPath("$.conteudo.length()").value(1))
                    .andExpect(jsonPath("$.conteudo[0].id").value(pagina == 0 ? a : b))
                    .andExpect(jsonPath("$.conteudo[0].estoque").value(pagina == 0 ? 0 : 10));
        }
    }
    // CAT06: todos os endpoints rejeitam parâmetros fora dos limites
    @Test void deveRejeitarPaginacaoInvalida() throws Exception {
        String admin = token("ADMIN");
        for (String rota : List.of("/api/categorias", "/api/produtos", "/api/unidades", "/api/produtos-unidades", "/api/produtos-unidades/cardapio/" + unidade())) {
            for (String[] parametro : List.of(new String[]{"pagina", "-1"}, new String[]{"tamanho", "0"}, new String[]{"tamanho", "101"})) {
                mockMvc.perform(consulta(rota, admin).param(parametro[0], parametro[1]))
                        .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
            }
        }
    }
    // CAT07: diferencia ausência de autenticação de ausência de permissão
    @Test void deveProtegerListagemAdministrativa() throws Exception {
        mockMvc.perform(get("/api/produtos-unidades")).andExpect(status().isUnauthorized());
        mockMvc.perform(consulta("/api/produtos-unidades", token("CLIENTE"))).andExpect(status().isForbidden());
    }
}