package br.com.raizesnordeste.raizesnordeste.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


// carrega o contexto completo da aplicação
@SpringBootTest

// permite testar os endpoints utilizando o MockMvc
@AutoConfigureMockMvc

// utiliza exclusivamente as configurações do ambiente de testes
@ActiveProfiles("test")
class ContratoHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // senha fictícia utilizada exclusivamente nos testes
    private static final String SENHA_TESTE = "ContratoHttp@2026!";

    // registra os usuários temporários para a limpeza posterior
    private final List<String> emailsUsuariosTeste = new ArrayList<>();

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

    // cria um administrador fictício e realiza a autenticação real
    private String autenticarAdministrador() throws Exception {

        verificarAmbienteDeTestes();

        // gera um e-mail exclusivo para evitar conflitos
        String email = "contrato.http." + UUID.randomUUID()
                + "@raizes.local";

        emailsUsuariosTeste.add(email);

        // cadastra o usuário utilizando uma senha protegida por BCrypt
        jdbcTemplate.update("""
                        INSERT INTO usuario (nome, email, senha_hash, ativo)
                        VALUES (?, ?, ?, ?)
                        """,
                "Administrador Teste HTTP",
                email,
                passwordEncoder.encode(SENHA_TESTE),
                true
        );

        Long usuarioId = jdbcTemplate.queryForObject(
                "SELECT id FROM usuario WHERE email = ?",
                Long.class,
                email
        );

        Long perfilId = jdbcTemplate.queryForObject(
                "SELECT id FROM perfil WHERE nome = ?",
                Long.class,
                "ADMIN"
        );

        // associa o perfil administrativo ao usuário temporário
        jdbcTemplate.update("""
                        INSERT INTO usuario_perfil (usuario_id, perfil_id)
                        VALUES (?, ?)
                        """,
                usuarioId,
                perfilId
        );

        // realiza o login pelo endpoint real da aplicação
        String corpo = """
                {
                    "email": "%s",
                    "senha": "%s"
                }
                """.formatted(email, SENHA_TESTE);

        String resposta = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(corpo)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // recupera o JWT sem expor seu conteúdo no terminal
        return JsonPath.read(resposta, "$.token");
    }

    // centraliza a validação do contrato padronizado de erros HTTP 400
    private void verificarErro400(
            ResultActions resultado,
            String caminho
    ) throws Exception {

        resultado
                // verifica o código HTTP e o formato da resposta
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))

                // verifica os campos do ErroResponseDTO
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").isString())
                .andExpect(jsonPath("$.erro").isNotEmpty())
                .andExpect(jsonPath("$.mensagem").isString())
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.caminho").value(caminho))

                // impede o armazenamento da resposta de erro em cache
                .andExpect(header().string(
                        HttpHeaders.CACHE_CONTROL, "no-store"))

                // garante que uma requisição inválida não retorne um JWT
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    // HTTP01: rejeita um corpo JSON sintaticamente incorreto
    @Test
    void deveRejeitarJsonMalformado() throws Exception {

        verificarErro400(
                mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":")
                ),
                "/api/auth/login"
        );
    }

    // HTTP02: rejeita uma requisição sem o corpo obrigatório
    @Test
    void deveRejeitarCorpoAusente() throws Exception {

        verificarErro400(
                mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                ),
                "/api/auth/login"
        );
    }

    // HTTP03: rejeita a ausência de um parâmetro obrigatório
    @Test
    void deveRejeitarParametroObrigatorioAusente() throws Exception {

        String token = autenticarAdministrador();

        // omite propositalmente o parâmetro tipo
        verificarErro400(
                mockMvc.perform(
                        get("/api/movimentacoes-estoque/tipo")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token
                                )
                ),
                "/api/movimentacoes-estoque/tipo"
        );
    }

    // HTTP04: rejeita um identificador incompatível com o tipo Long
    @Test
    void deveRejeitarIdentificadorInvalido() throws Exception {

        verificarErro400(
                mockMvc.perform(
                        get("/api/produtos/abc")
                ),
                "/api/produtos/abc"
        );
    }

    // HTTP05: rejeita parâmetros de paginação não numéricos
    @Test
    void deveRejeitarPaginacaoNaoNumerica() throws Exception {

        verificarErro400(
                mockMvc.perform(
                        get("/api/produtos")
                                .param("pagina", "abc")
                ),
                "/api/produtos"
        );

        verificarErro400(
                mockMvc.perform(
                        get("/api/produtos")
                                .param("tamanho", "abc")
                ),
                "/api/produtos"
        );
    }

    // HTTP06: rejeita um valor inexistente no enum de movimentações
    @Test
    void deveRejeitarEnumInvalido() throws Exception {

        String token = autenticarAdministrador();

        verificarErro400(
                mockMvc.perform(
                        get("/api/movimentacoes-estoque/tipo")
                                .param("tipo", "INVALIDO")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token
                                )
                ),
                "/api/movimentacoes-estoque/tipo"
        );
    }

    // remove exclusivamente os usuários criados durante os testes
    @AfterEach
    void limparDadosDeTeste() {

        verificarAmbienteDeTestes();

        for (String email : emailsUsuariosTeste) {

            // remove possíveis registros de auditoria do usuário fictício
            jdbcTemplate.update("""
                    DELETE a FROM auditoria a
                    JOIN usuario u ON u.id = a.usuario_id
                    WHERE u.email = ?
                    """, email);

            // remove os vínculos com os perfis de acesso
            jdbcTemplate.update("""
                    DELETE up FROM usuario_perfil up
                    JOIN usuario u ON u.id = up.usuario_id
                    WHERE u.email = ?
                    """, email);

            // remove somente o usuário temporário correspondente
            jdbcTemplate.update(
                    "DELETE FROM usuario WHERE email = ?",
                    email
            );
        }

        emailsUsuariosTeste.clear();
    }
}