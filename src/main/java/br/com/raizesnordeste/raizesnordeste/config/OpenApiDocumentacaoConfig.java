package br.com.raizesnordeste.raizesnordeste.config;

import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import br.com.raizesnordeste.raizesnordeste.util.PaginacaoUtils;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;


// centraliza os refinamentos da documentação OpenAPI
@Configuration
public class OpenApiDocumentacaoConfig {

    // identifica o formato JSON utilizado nas respostas da API
    private static final String JSON = "application/json";

    // personaliza a documentação sem alterar o comportamento dos endpoints
    @Bean
    public OpenApiCustomizer personalizarDocumentacao() {

        return openApi -> {

            // verifica se existem endpoints documentados
            if (openApi.getPaths() == null) {
                return;
            }

            // percorre todos os caminhos e operações da API
            openApi.getPaths().forEach((caminho, item) ->

                            item.readOperations().forEach(operacao -> {

                                // documenta os limites dos parâmetros de paginação
                                // utiliza o mesmo limite máximo definido nas regras da aplicação
                                if (operacao.getParameters() != null) {

                                    operacao.getParameters().forEach(parametro -> {

                                        // considera somente parâmetros de consulta com esquema definido
                                        if (!"query".equals(parametro.getIn())
                                                || parametro.getSchema() == null) {
                                            return;
                                        }

                                        // a numeração das páginas começa em zero
                                        if ("pagina".equals(parametro.getName())) {

                                            parametro.setDescription(
                                                    "Número da página, começando em zero."
                                            );

                                            parametro.getSchema().setMinimum(BigDecimal.ZERO);
                                        }

                                        // limita a quantidade de registros retornados por página
                                        if ("tamanho".equals(parametro.getName())) {

                                            parametro.setDescription(
                                                    "Quantidade de registros por página, entre 1 e "
                                                            + PaginacaoUtils.TAMANHO_MAXIMO + "."
                                            );

                                            parametro.getSchema().setMinimum(BigDecimal.ONE);

                                            parametro.getSchema().setMaximum(
                                                    BigDecimal.valueOf(PaginacaoUtils.TAMANHO_MAXIMO)
                                            );
                                        }
                                    });
                                }

                                // ignora operações sem respostas documentadas
                                if (operacao.getResponses() == null) {
                                    return;
                                }

                                // percorre os códigos HTTP documentados
                                operacao.getResponses().forEach((codigo, resposta) -> {

                                    Content conteudo = resposta.getContent();

                                    // preserva respostas que não possuem corpo
                                    if (conteudo == null) {
                                        return;
                                    }

                                    // padroniza o formato das respostas JSON
                                    if (conteudo.containsKey("*/*")
                                            && !conteudo.containsKey(JSON)) {

                                        MediaType formato = conteudo.remove("*/*");

                                        conteudo.addMediaType(JSON, formato);
                                    }

                                    // recupera a representação JSON da resposta
                                    MediaType formatoJson = conteudo.get(JSON);

                                    if (formatoJson == null) {
                                        return;
                                    }

                                    // personaliza somente os códigos de erro conhecidos
                                    if (codigo.matches("400|401|403|404|409")) {

                                        // cria um exemplo específico para a operação
                                        Example exemplo = new Example()
                                                .summary(descreverErro(codigo))
                                                .value(criarExemploErro(codigo, caminho));

                                        // substitui exemplos genéricos por exemplos coerentes
                                        formatoJson.setExample(null);
                                        formatoJson.setExamples(null);
                                        formatoJson.addExamples("erro", exemplo);
                                    }
                                });
                            })
            );
        };
    }

    // monta um exemplo seguindo o contrato do ErroResponseDTO
    private Map<String, Object> criarExemploErro(
            String codigo,
            String caminho
    ) {

        // utiliza valores fictícios nos parâmetros presentes na URL
        String caminhoExemplo = caminho.replaceAll("\\{[^}]+}", "1");

        // preserva a ordem dos campos na representação do exemplo
        Map<String, Object> exemplo = new LinkedHashMap<>();

        exemplo.put("timestamp", "2026-12-01T10:30:00");
        exemplo.put("status", Integer.parseInt(codigo));
        exemplo.put("erro", descreverErro(codigo));
        exemplo.put("mensagem", mensagemExemplo(codigo));
        exemplo.put("caminho", caminhoExemplo);

        return exemplo;
    }

    // apresenta a descrição correspondente ao código HTTP
    private String descreverErro(String codigo) {

        return switch (codigo) {
            case "400" -> "Bad Request";
            case "401" -> "Unauthorized";
            case "403" -> "Forbidden";
            case "404" -> "Not Found";
            case "409" -> "Conflict";
            default -> "Error";
        };
    }

    // fornece mensagens ilustrativas para cada categoria de erro
    private String mensagemExemplo(String codigo) {

        return switch (codigo) {
            case "400" -> "Os dados informados são inválidos.";
            case "401" -> "Autenticação necessária ou inválida.";
            case "403" -> "Acesso negado ao recurso solicitado.";
            case "404" -> "Recurso não encontrado.";
            case "409" -> "A operação viola uma regra de negócio.";
            default -> "Não foi possível realizar a operação.";
        };
    }
}