# Evidências do projeto — Raízes do Nordeste

Esta pasta reúne as evidências de desenvolvimento, execução, testes e documentação da API REST Raízes do Nordeste.

O objetivo é demonstrar o funcionamento das funcionalidades implementadas, a aplicação das regras de negócio, a persistência dos dados, a documentação da API, a evolução do projeto e o tratamento adequado dos cenários de sucesso e de erro.

## 1. Evidências do Postman

Os testes realizados no Postman verificam o comportamento da API por meio de requisições HTTP, considerando os contratos dos endpoints, as respostas retornadas e os mecanismos de segurança.

| Evidência | Descrição |
| --- | --- |
| [Execução oficial dos 43 testes](postman/execucao-oficial-43-testes.png) | Registro visual da execução da coleção oficial de testes da API. |

### Execução oficial

![Execução oficial dos testes no Postman](postman/execucao-oficial-43-testes.png)

A coleção utilizada está disponível na pasta [Postman](../postman/README.md), permitindo a reprodução dos cenários em um ambiente local devidamente configurado.

## 2. Escopo das validações

A estratégia de testes do projeto contempla:

- Autenticação e autorização por perfil de acesso.
- Cadastro e consulta de recursos.
- Validação dos dados recebidos pela API.
- Aplicação das regras de negócio.
- Processamento simulado de pagamentos.
- Controle de estoque por unidade.
- Gerenciamento de consentimentos.
- Programa de fidelidade.
- Registro e consulta de auditoria.
- Padronização das respostas HTTP.
- Tratamento de operações inválidas ou não autorizadas.

## 3. Testes automatizados

Além dos testes realizados no Postman, o projeto possui testes automatizados desenvolvidos com JUnit e Spring Boot Test.

Os testes estão disponíveis no diretório [`src/test`](../../src/test), contemplando testes unitários e de integração.

### 3.1. Execução oficial

A validação final dos testes automatizados foi realizada em 03/12/2026, utilizando o Maven Wrapper.

O comando utilizado foi:

```powershell
# limpa os artefatos anteriores e executa todos os testes
.\mvnw.cmd clean test
```

### 3.2. Resultados obtidos

| Indicador | Resultado |
| --- | --- |
| Testes executados | 240 |
| Testes aprovados | 240 |
| Falhas | 0 |
| Erros | 0 |
| Testes ignorados | 0 |
| Taxa de aprovação | 100% |
| Tempo total de execução | 56,415 segundos |
| Resultado do build | BUILD SUCCESS |

A taxa de aprovação representa o percentual de testes executados com sucesso, não correspondendo necessariamente ao percentual de cobertura do código-fonte.

### 3.3. Evidência da execução

![Execução oficial dos 240 testes automatizados](maven/execucao-oficial-240-testes.png)

- [Visualizar evidência em tamanho original](maven/execucao-oficial-240-testes.png)

As instruções de configuração e execução estão disponíveis no [README principal](../../README.md).

## 4. Organização das evidências

As evidências estão organizadas por ferramenta e finalidade.

| Diretório | Descrição | Quantidade de imagens |
| --- | --- | ---: |
| [Maven](maven/) | Execução oficial dos testes automatizados. | 1 |
| [Postman](postman/) | Execução oficial da coleção de testes da API. | 1 |
| [Swagger](swagger/) | Documentação dos endpoints, autenticação JWT, contratos, requisições e respostas da API. | 13 |
| [MySQL](mysql/) | Estrutura do banco, migrations, chaves, integridade e persistência dos dados. | 8 |
| [GitHub](github/) | Organização do repositório, documentação, diagramas e histórico de commits. | 15 |
| **Total** | | **38** |

### 4.1. Estrutura dos diretórios

```text
evidencias/
├── README.md
├── github/
├── maven/
├── mysql/
├── postman/
└── swagger/
```

### 4.2. Evidências do Swagger

As evidências demonstram a documentação da API REST por meio do OpenAPI/Swagger, incluindo:

- Visão geral da API e seus módulos.
- Autenticação baseada em JWT.
- Exemplos de requisições e respostas.
- Execução de requisição autenticada.
- Contratos de entrada e saída.
- Estrutura padronizada das respostas de erro.

[Consultar evidências do Swagger](swagger/)

### 4.3. Evidências do MySQL

As evidências demonstram a persistência e a organização dos dados, incluindo:

- Estrutura das tabelas.
- Histórico das migrations Flyway.
- Chaves primárias e estrangeiras.
- Integridade referencial.
- Quantidade de registros.
- Cardápio e estoque por unidade.
- Relacionamentos entre pedidos, itens e pagamentos.

[Consultar evidências do MySQL](mysql/)

### 4.4. Evidências do GitHub

As evidências demonstram a organização e a evolução do projeto, incluindo:

- Visão geral do repositório.
- Documentação de configuração e execução.
- Histórico de commits.
- Estrutura do código-fonte.
- Organização da documentação técnica.
- Diagramas de modelagem.

[Consultar evidências do GitHub](github/)

### 4.5. Considerações sobre as evidências

O diretório contém 38 imagens de evidências, além deste arquivo README, totalizando 39 arquivos.

As evidências registram os resultados obtidos durante o desenvolvimento e a validação acadêmica do projeto.

Os resultados de novas execuções podem variar conforme a configuração do ambiente, os dados existentes e a versão do código utilizada.

## 5. Segurança e privacidade

As evidências disponibilizadas publicamente não devem conter informações sensíveis, como:

- Senhas de usuários.
- Credenciais de acesso ao banco de dados.
- Chaves secretas utilizadas na assinatura de tokens JWT.
- Tokens de autenticação válidos.
- Dados pessoais reais de clientes ou funcionários.

Os testes utilizam dados destinados à demonstração e à validação acadêmica do sistema.

## 6. Documentação relacionada

- [Coleção de testes do Postman](../postman/README.md)
- [Casos de uso](../casos-de-uso.md)
- [Regras de negócio](../regras-de-negocio.md)
- [Diagramas](../diagramas/README.md)
- [Índice da documentação](../README.md)
- [README principal do projeto](../../README.md)