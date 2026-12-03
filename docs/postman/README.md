# Coleção Postman — Raízes do Nordeste

Esta pasta contém a coleção oficial de testes HTTP da API REST Raízes do Nordeste, elaborada para facilitar a validação das funcionalidades, dos contratos da API e das regras de negócio implementadas.

## 1. Arquivo disponibilizado

| Arquivo | Descrição |
| --- | --- |
| [RaizesNordeste.postman_collection.json](RaizesNordeste.postman_collection.json) | Coleção de requisições e testes da API REST. |

A coleção permite reproduzir os cenários de validação sem a necessidade de desenvolver uma interface gráfica para a aplicação.

## 2. Pré-requisitos

Antes de executar a coleção, é necessário possuir:

- Postman instalado.
- Java 21.
- MySQL configurado e em execução.
- Aplicação Raízes do Nordeste configurada.
- Migrações do Flyway aplicadas.
- Usuário administrador disponível para autenticação.
- Variáveis de ambiente necessárias à execução da aplicação.

As instruções de configuração do ambiente estão disponíveis no [README principal](../../README.md).

## 3. Importação da coleção

1. Abra o Postman.
2. Clique na opção **Import**.
3. Selecione o arquivo `RaizesNordeste.postman_collection.json`.
4. Confirme a importação.
5. Localize a coleção importada na seção **Collections**.

## 4. Configuração

Após importar a coleção, acesse a seção **Variables** e confira as variáveis utilizadas pelas requisições.

A URL padrão da aplicação em ambiente local é:

```text
http://localhost:8080
```

Configure o endereço da API e as credenciais de demonstração conforme as variáveis existentes na coleção.

As credenciais devem ser preenchidas localmente no Postman, sem serem compartilhadas ou versionadas no GitHub.

Antes de iniciar os testes, confirme que a aplicação está em execução.

A documentação interativa pode ser acessada pelo Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

## 5. Autenticação e autorização

A API utiliza autenticação baseada em JSON Web Token (JWT).

A obtenção do token é realizada por meio do endpoint:

```http
POST /api/auth/login
```

Exemplo de corpo da requisição:

```json
{
  "email": "admin@raizes.local",
  "senha": "SENHA_CONFIGURADA_LOCALMENTE"
}
```

O valor apresentado para a senha é apenas ilustrativo e deve ser substituído pela credencial configurada no ambiente local.

Nas requisições protegidas, o token deve ser enviado no cabeçalho:

```http
Authorization: Bearer TOKEN_JWT
```

A autorização considera os seguintes perfis:

| Perfil | Finalidade |
| --- | --- |
| ADMIN | Administração geral do sistema. |
| GERENTE | Operações gerenciais nas unidades vinculadas. |
| ATENDENTE | Operações de atendimento na unidade vinculada. |
| CLIENTE | Operações relacionadas aos próprios pedidos, consentimentos e fidelidade. |

## 6. Execução da coleção

Para executar a coleção completa:

1. Selecione a coleção importada.
2. Clique em **Run collection** ou na opção equivalente do Collection Runner.
3. Mantenha a ordem original das requisições.
4. Configure uma iteração.
5. Inicie a execução.
6. Aguarde a conclusão dos testes.
7. Analise os resultados apresentados pelo Postman.

A ordem das requisições deve ser preservada, pois determinados cenários dependem de autenticação, identificadores ou recursos obtidos em operações anteriores.

A coleção realiza operações que podem modificar os dados do banco de dados. Portanto, deve ser executada exclusivamente em um ambiente local destinado à demonstração e à validação.

## 7. Estratégia de testes

A validação da API contempla cenários positivos e negativos.

### 7.1. Cenários positivos

Verificam o comportamento esperado da aplicação quando as requisições possuem dados válidos e respeitam as permissões e regras de negócio.

### 7.2. Cenários negativos

Verificam a capacidade da aplicação de rejeitar operações inválidas, acessos não autorizados, recursos inexistentes e conflitos de regras de negócio.

### 7.3. Códigos HTTP

Entre os principais códigos HTTP utilizados pela API estão:

| Código | Significado |
| --- | --- |
| 200 OK | Operação realizada com sucesso. |
| 201 Created | Recurso criado com sucesso. |
| 204 No Content | Operação concluída sem corpo de resposta. |
| 400 Bad Request | Dados ou parâmetros inválidos. |
| 401 Unauthorized | Autenticação ausente ou inválida. |
| 403 Forbidden | Usuário sem permissão para a operação. |
| 404 Not Found | Recurso não encontrado. |
| 409 Conflict | Conflito de dados ou de regra de negócio. |

Uma resposta HTTP de erro não representa necessariamente uma falha no teste. Nos cenários negativos, a rejeição correta da operação constitui o resultado esperado.

## 8. Evidência de execução

A execução oficial da coleção foi registrada durante a validação acadêmica do projeto.

- [Evidência da execução dos 43 testes](../evidencias/postman/execucao-oficial-43-testes.png)
- [Documentação das evidências](../evidencias/README.md)

A coleção Postman complementa os testes automatizados desenvolvidos com JUnit e Spring Boot Test, permitindo validar a API por meio de requisições HTTP realizadas externamente à aplicação.

## 9. Cuidados durante a execução

- Não utilizar dados pessoais reais.
- Não utilizar credenciais de ambientes de produção.
- Não compartilhar tokens JWT válidos.
- Não versionar senhas ou chaves secretas.
- Verificar as variáveis da coleção antes de iniciar os testes.
- Preservar a ordem das requisições.
- Considerar os dados existentes no banco antes de repetir uma execução.
- Utilizar exclusivamente ambientes destinados a testes e demonstrações.

Os pagamentos realizados pela API são simulados e não envolvem transações financeiras reais.

## 10. Solução de problemas

| Problema | Verificação recomendada |
| --- | --- |
| Connection refused | Verificar se a aplicação está em execução e se a URL está correta. |
| HTTP 401 inesperado | Verificar as credenciais e a validade do token JWT. |
| HTTP 403 inesperado | Verificar o perfil e as permissões do usuário. |
| HTTP 404 inesperado | Verificar os identificadores e a existência dos recursos. |
| HTTP 409 inesperado | Verificar os dados existentes e as regras de negócio aplicáveis. |
| Falha em requisições dependentes | Verificar os resultados das requisições anteriores e as variáveis da coleção. |

## 11. Documentação relacionada

- [README principal do projeto](../../README.md)
- [Índice da documentação](../README.md)
- [Casos de uso](../casos-de-uso.md)
- [Regras de negócio](../regras-de-negocio.md)
- [Diagramas](../diagramas/README.md)
- [Evidências de testes](../evidencias/README.md)