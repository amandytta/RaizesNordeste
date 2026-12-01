package br.com.raizesnordeste.raizesnordeste.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


// centraliza as configurações da documentação OpenAPI
@Configuration
public class OpenApiConfig {

    // identifica o esquema de autenticação utilizado na documentação
    public static final String BEARER_AUTH = "bearerAuth";

    // configura as informações gerais da API e o suporte ao JWT
    @Bean
    public OpenAPI configurarOpenAPI() {

        return new OpenAPI()

                // apresenta as informações principais do projeto
                .info(new Info()
                        .title("Raízes do Nordeste - API REST")
                        .version("1.0.0")
                        .description("""
                                API REST para gerenciamento da rede
                                Raízes do Nordeste.

                                Contempla usuários, unidades, categorias,
                                produtos, cardápios, pedidos multicanal,
                                pagamentos simulados, controle de estoque,
                                consentimentos LGPD, auditoria e fidelidade.

                                Os endpoints protegidos utilizam
                                autenticação JWT e autorização por perfil.

                                Projeto acadêmico de desenvolvimento Back-end.
                                """))

                // disponibiliza o esquema de autenticação no Swagger UI
                .components(new Components()
                        .addSecuritySchemes(
                                BEARER_AUTH,
                                new SecurityScheme()

                                        // utiliza autenticação HTTP
                                        .type(SecurityScheme.Type.HTTP)

                                        // envia o token no cabeçalho Authorization
                                        .scheme("bearer")

                                        // identifica o formato do token
                                        .bearerFormat("JWT")

                                        // orienta o usuário sobre a autenticação
                                        .description("""
                                                Realize o login pelo endpoint
                                                POST /api/auth/login e informe
                                                somente o token JWT recebido,
                                                sem adicionar o prefixo Bearer.
                                                """)
                        ));
    }
}