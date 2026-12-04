# Raízes do Nordeste — API REST

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D)
![Testes automatizados](https://img.shields.io/badge/Testes%20automatizados-240%20aprovados-brightgreen)
![Postman](https://img.shields.io/badge/Postman-43%20validações%20aprovadas-brightgreen)

## 1. Sobre o projeto

O Raízes do Nordeste é uma aplicação Back-end desenvolvida como parte de um projeto acadêmico, com o objetivo de atender às necessidades operacionais e administrativas de uma rede de estabelecimentos do setor alimentício.

A solução disponibiliza uma API REST responsável pelo gerenciamento de usuários, unidades, catálogo de produtos, estoque, pedidos, pagamentos simulados, consentimentos, fidelidade e auditoria.

O projeto foi desenvolvido como um Produto Mínimo Viável (MVP), considerando requisitos de segurança, integridade dos dados, organização arquitetural, atendimento multicanal e proteção de dados pessoais.

Além dos objetivos acadêmicos, o projeto busca demonstrar a aplicação prática de conceitos de desenvolvimento Back-end, engenharia de software, modelagem de dados e testes.

## 2. Funcionalidades

### Autenticação e usuários

- Cadastro de clientes.
- Autenticação utilizando JWT.
- Armazenamento seguro de senhas com BCrypt.
- Cadastro administrativo de funcionários.
- Controle de acesso baseado em perfis.
- Gerenciamento de vínculos entre funcionários e unidades.

### Unidades e catálogo

- Cadastro e consulta de unidades.
- Cadastro e consulta de categorias.
- Cadastro e consulta de produtos.
- Associação de produtos às unidades.
- Controle de preços, disponibilidade e estoque por unidade.
- Consulta pública de cardápios.

### Estoque

- Registro de entradas e saídas de produtos.
- Consulta de saldos e histórico de movimentações.
- Controle de estoque individualizado por unidade.
- Validação de quantidades e disponibilidade.
- Prevenção de operações que resultem em estoque negativo.
- Baixa automática de estoque após aprovação de pagamento.

### Pedidos e atendimento multicanal

- Cadastro de pedidos com múltiplos itens.
- Cálculo automático dos valores pela API.
- Preservação do nome e do preço dos produtos no momento da compra.
- Consulta de pedidos conforme o perfil do usuário.
- Acompanhamento do status dos pedidos.
- Cancelamento de pedidos que aguardam pagamento.
- Identificação do canal de atendimento.

Os canais disponíveis são:

| Canal | Descrição |
| --- | --- |
| APP | Aplicativo |
| TOTEM | Totem de autoatendimento |
| BALCAO | Atendimento presencial no balcão |
| PICKUP | Atendimento para retirada |
| WEB | Plataforma web |

### Pagamentos

- Processamento por gateway de pagamento simulado.
- Simulação de pagamentos por PIX, crédito e débito.
- Simulação de aprovação e recusa.
- Histórico de tentativas de pagamento.
- Prevenção de pagamentos aprovados duplicados.
- Integração transacional com pedidos, estoque, fidelidade e auditoria.

### Privacidade e LGPD

- Registro de consentimentos para marketing e fidelidade.
- Controle de versões dos termos de consentimento.
- Revogação de consentimentos.
- Consulta do histórico de decisões.
- Verificação da validade dos consentimentos.

### Fidelidade

- Consulta de saldo e histórico de pontos.
- Crédito de pontos após pagamentos aprovados de clientes elegíveis.
- Concessão de um ponto por real inteiro pago.
- Resgate de 100 pontos por um benefício simulado de R$ 5,00.
- Controle de elegibilidade mediante consentimento válido.
- Prevenção de créditos duplicados e resgates com saldo insuficiente.

### Auditoria

- Registro de operações relevantes do sistema.
- Identificação do usuário responsável, quando aplicável.
- Registro de ações, entidades, identificadores e detalhes.
- Consulta administrativa com filtros e paginação.
- Preservação do histórico sem endpoints de edição ou exclusão.

## 3. Tecnologias utilizadas

| Tecnologia | Finalidade |
| --- | --- |
| Java 21 | Linguagem de programação |
| Spring Boot 4.1.2 | Framework principal |
| Spring Web MVC | Desenvolvimento da API REST |
| Spring Data JPA | Camada de persistência |
| Hibernate | Mapeamento objeto-relacional |
| Spring Security | Autenticação e autorização |
| JWT | Autenticação baseada em tokens |
| BCrypt | Proteção de senhas |
| Jakarta Validation | Validação de dados |
| MySQL 8 | Banco de dados relacional |
| Flyway | Versionamento do banco de dados |
| Maven | Gerenciamento de dependências e build |
| Springdoc OpenAPI 3.2.1 | Documentação interativa da API |
| JUnit | Testes automatizados |
| Mockito | Simulação de dependências em testes |
| MockMvc | Testes de endpoints HTTP |
| Postman | Testes e validação da API |
| PlantUML | Modelagem UML |
| MySQL Workbench | Modelagem do banco de dados |
| Git e GitHub | Controle de versão |

## 4. Arquitetura

A aplicação utiliza uma arquitetura monolítica organizada em camadas, com separação de responsabilidades entre apresentação, regras de negócio e persistência.

```text
Cliente HTTP / Postman / Swagger
                |
                v
       Spring Security / JWT
                |
                v
           Controllers
                |
                v
             Services
                |
                v
           Repositories
                |
                v
         JPA / Hibernate
                |
                v
              MySQL
```

Os controllers recebem as requisições HTTP e encaminham as operações para os services.

Os services concentram as regras de negócio, validações, verificações de permissões e operações transacionais.

Os repositories são responsáveis pelo acesso aos dados, utilizando os recursos do Spring Data JPA.

Os DTOs permitem separar os contratos da API das entidades persistidas, evitando a exposição direta de informações internas do domínio.

O tratamento centralizado de exceções contribui para a padronização das respostas de erro.

## 5. Estrutura do projeto

```text
RaizesNordeste/
├── docs/
│   ├── diagramas/
│   ├── evidencias/
│   ├── postman/
│   ├── casos-de-uso.md
│   ├── regras-de-negocio.md
│   ├── promocoes-e-campanhas.md
│   └── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── br/com/raizesnordeste/raizesnordeste/
│   │   └── resources/
│   │       ├── db/migration/
│   │       └── application.properties
│   └── test/
│       ├── java/
│       └── resources/
│           └── application-test.properties
├── .env.example
├── .gitignore
├── application-local.properties.example
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

A estrutura acima apresenta os principais diretórios e arquivos necessários para compreender, configurar e executar o projeto.

## 6. Pré-requisitos

Para executar a aplicação localmente, é necessário possuir:

- Java Development Kit (JDK) 21.
- MySQL Server 8, com o serviço em execução.
- Git.
- Conexão com a internet para obtenção inicial das dependências Maven.

Ferramentas opcionais:

- IntelliJ IDEA ou outra IDE compatível com Java.
- MySQL Workbench.
- Postman.
- Plugin PlantUML para visualização e edição dos diagramas UML.

O projeto disponibiliza o Maven Wrapper, dispensando a instalação global do Maven.

## 7. Instalação e configuração

Os comandos apresentados nesta seção utilizam Windows PowerShell.

### 7.1. Clonar o repositório

```powershell
# clona o repositorio do projeto
git clone https://github.com/amandytta/RaizesNordeste.git

# acessa o diretorio do projeto
cd RaizesNordeste

# verifica a versao do Java
java -version

# verifica o Maven Wrapper
.\mvnw.cmd -version
```

### 7.2. Configurar o banco de desenvolvimento

Acesse o MySQL utilizando uma conta com permissões administrativas e execute:

```sql
-- cria o banco de desenvolvimento
CREATE DATABASE IF NOT EXISTS raizes_nordeste
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- cria um usuario exclusivo para desenvolvimento
-- substitua o valor indicado por uma senha segura
CREATE USER 'raizes_dev'@'localhost'
    IDENTIFIED BY 'SUBSTITUA_POR_UMA_SENHA_SEGURA';

-- concede permissoes somente no banco de desenvolvimento
GRANT ALL PRIVILEGES ON raizes_nordeste.*
    TO 'raizes_dev'@'localhost';
```

Caso o usuário já exista, utilize suas credenciais atuais ou ajuste sua configuração conforme necessário.

Não é necessário criar manualmente as tabelas da aplicação. As migrations do Flyway são executadas durante a inicialização.

### 7.3. Criar o arquivo de configuração local

```powershell
# cria a configuracao privada a partir do modelo
# preserva o arquivo caso ele ja exista
if (-not (Test-Path "application-local.properties")) {
    Copy-Item "application-local.properties.example" `
        "application-local.properties"
}
```

O arquivo `application-local.properties` contém as configurações específicas do ambiente local e está protegido pelo `.gitignore`.

O arquivo `.env.example` apresenta as variáveis necessárias para configuração do projeto.

O Spring Boot não carrega automaticamente arquivos `.env`. Neste projeto, as variáveis são definidas diretamente no ambiente de execução.

### 7.4. Configurar as variáveis de ambiente

Execute os comandos abaixo no mesmo terminal que será utilizado para iniciar a aplicação:

```powershell
# define o usuario do banco de desenvolvimento
$env:RAIZES_DB_USERNAME = "raizes_dev"

# solicita a senha do banco sem exibi-la no terminal
$senhaBanco = Read-Host "Senha do banco de desenvolvimento" -AsSecureString

$env:RAIZES_DB_PASSWORD = [System.Net.NetworkCredential]::new(
    "", $senhaBanco
).Password

Remove-Variable senhaBanco

# gera uma chave JWT aleatoria de 32 bytes
$chaveJwt = New-Object byte[] 32
$gerador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$gerador.GetBytes($chaveJwt)

# converte a chave para Base64
$env:RAIZES_JWT_SECRET = [Convert]::ToBase64String($chaveJwt)

# libera os recursos utilizados na geracao
$gerador.Dispose()
Remove-Variable chaveJwt, gerador
```

As variáveis definidas dessa maneira permanecem disponíveis durante a sessão atual do PowerShell.

A geração de uma nova chave JWT invalida os tokens anteriormente emitidos com outra chave.

Em ambientes permanentes, recomenda-se utilizar um mecanismo seguro de gerenciamento de segredos.

### 7.5. Criar o administrador inicial

Para permitir o acesso às funcionalidades administrativas, a aplicação disponibiliza um mecanismo de inicialização do administrador.

No arquivo `application-local.properties`, altere temporariamente:

```properties
# habilita a criacao inicial do administrador
app.bootstrap.admin.enabled=true
```

Os dados do administrador podem ser configurados pelas seguintes propriedades:

```properties
# define os dados do administrador inicial
app.bootstrap.admin.nome=Administrador Local
app.bootstrap.admin.email=admin@raizes.local
app.bootstrap.admin.senha=${RAIZES_ADMIN_PASSWORD}
```

Defina uma senha segura no terminal:

```powershell
# solicita a senha do administrador sem exibi-la
$senhaAdmin = Read-Host "Senha do administrador inicial" -AsSecureString

$env:RAIZES_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new(
    "", $senhaAdmin
).Password

Remove-Variable senhaAdmin
```

Após a primeira inicialização bem-sucedida e a confirmação da criação do administrador, interrompa a aplicação e desabilite novamente o mecanismo:

```properties
# desabilita a inicializacao automatica do administrador
app.bootstrap.admin.enabled=false
```

A senha do administrador não deve ser registrada no código-fonte, na documentação ou no histórico do Git.

## 8. Executando a aplicação

Com o MySQL em execução e as variáveis de ambiente configuradas, execute:

```powershell
# inicia a aplicacao Spring Boot
.\mvnw.cmd spring-boot:run
```

A aplicação estará disponível, por padrão, em:

http://localhost:8080

Durante a inicialização, o Flyway aplica as migrations pendentes e o Hibernate valida a estrutura do banco de dados.

O projeto possui 16 migrations versionadas, responsáveis pela criação e evolução da estrutura relacional.

Para interromper a aplicação, utilize `Ctrl + C` no terminal.

Em sistemas Linux ou macOS, utilize `./mvnw` no lugar de `.\mvnw.cmd`, configurando as variáveis de ambiente conforme o shell utilizado.

## 9. Documentação da API

A documentação interativa da API é disponibilizada por meio do Swagger UI e da especificação OpenAPI.

| Recurso | Endereço |
| --- | --- |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Interface Swagger | http://localhost:8080/swagger-ui/index.html |
| Especificação OpenAPI | http://localhost:8080/v3/api-docs |

A documentação contempla 45 operações da API, incluindo parâmetros, estruturas de requisição e resposta, códigos HTTP e requisitos de autenticação.

### 9.1. Autenticação

Para acessar endpoints protegidos, realize uma requisição:

```http
POST /api/auth/login
Content-Type: application/json
```

Exemplo de corpo da requisição:

```json
{
  "email": "admin@raizes.local",
  "senha": "SUA_SENHA"
}
```

Utilize o token JWT retornado pela autenticação nas requisições protegidas:

```http
Authorization: Bearer SEU_TOKEN_JWT
```

No Swagger UI, o token pode ser informado por meio do botão **Authorize**.

Os tokens possuem validade configurada de 3.600 segundos.

### 9.2. Principais recursos da API

| Recurso | Caminho base |
| --- | --- |
| Autenticação | `/api/auth` |
| Usuários | `/api/usuarios` |
| Unidades | `/api/unidades` |
| Categorias | `/api/categorias` |
| Produtos | `/api/produtos` |
| Produtos por unidade | `/api/produtos-unidades` |
| Movimentações de estoque | `/api/movimentacoes-estoque` |
| Pedidos | `/api/pedidos` |
| Pagamentos | `/api/pedidos/{pedidoId}/pagamentos` |
| Consentimentos | `/api/consentimentos` |
| Fidelidade | `/api/fidelidade` |
| Auditoria | `/api/auditorias` |

A especificação OpenAPI deve ser consultada para verificar os métodos HTTP, parâmetros, permissões e contratos completos de cada operação.

### 9.3. Paginação

Os endpoints de listagem paginada utilizam os parâmetros:

| Parâmetro | Descrição | Valor padrão |
| --- | --- | --- |
| `pagina` | Número da página, iniciando em zero | 0 |
| `tamanho` | Quantidade de registros por página | 20 |

O tamanho máximo permitido é de 100 registros por página.

Exemplo:

```http
GET /api/produtos?pagina=0&tamanho=20
```

Exemplo de resposta paginada sem registros:

```json
{
  "conteudo": [],
  "pagina": 0,
  "tamanho": 20,
  "totalElementos": 0,
  "totalPaginas": 0,
  "primeira": true,
  "ultima": true
}
```

### 9.4. Respostas HTTP

A API utiliza códigos de status HTTP de acordo com o resultado das operações.

| Código | Significado |
| --- | --- |
| 200 | Operação realizada com sucesso |
| 201 | Recurso criado com sucesso |
| 400 | Dados ou parâmetros inválidos |
| 401 | Autenticação ausente ou inválida |
| 403 | Acesso não autorizado |
| 404 | Recurso não encontrado |
| 409 | Conflito com regras de negócio ou integridade |

As respostas de erro tratadas pela aplicação seguem uma estrutura padronizada, contendo timestamp, status, erro, mensagem e caminho da requisição.

## 10. Perfis de acesso

| Perfil | Responsabilidades |
| --- | --- |
| CLIENTE | Realizar pedidos, pagamentos, consultas próprias, consentimentos e operações de fidelidade. |
| ATENDENTE | Executar operações de atendimento nas unidades autorizadas. |
| GERENTE | Executar operações de atendimento e gerenciamento de estoque nas unidades autorizadas. |
| ADMIN | Administrar usuários, unidades, catálogo, estoque, pedidos e consultar auditorias. |

O atendente pode possuir, no máximo, um vínculo ativo com uma unidade.

O gerente pode possuir vínculos ativos com múltiplas unidades.

O administrador não necessita de vínculo com uma unidade para exercer suas permissões administrativas.

As permissões são verificadas tanto na configuração de segurança quanto nas regras de negócio aplicáveis.

## 11. Modelagem do banco de dados

O banco de dados foi modelado utilizando MySQL Workbench, considerando integridade referencial, chaves primárias, chaves estrangeiras e relacionamentos entre entidades.

### Diagrama Entidade-Relacionamento

[![Diagrama Entidade-Relacionamento](docs/diagramas/DER-RaizesNordeste.png)](docs/diagramas/DER-RaizesNordeste.svg)

- [Visualizar DER em formato vetorial](docs/diagramas/DER-RaizesNordeste.svg)
- [Modelo editável do MySQL Workbench](docs/diagramas/DER-RaizesNordeste.mwb)
- [Documentação completa dos diagramas](docs/diagramas/README.md)

## 12. Modelagem UML

A documentação contempla diagramas de casos de uso, classes e sequência.

| Categoria | Diagramas |
| --- | --- |
| Casos de uso | Cliente, operacional e administrativo |
| Classes | Domínio completo, usuários e unidades, catálogo e estoque, pedidos e pagamentos, privacidade, fidelidade e auditoria |
| Sequência | Pedido e pagamento, movimentação de estoque |

Os diagramas estão disponíveis nos formatos PNG, SVG e PlantUML.

Consulte o [índice dos diagramas](docs/diagramas/README.md) para acessar as representações gráficas e seus arquivos editáveis.

## 13. Testes automatizados

A aplicação possui testes unitários e de integração destinados à validação das regras de negócio, persistência, segurança, contratos HTTP e operações concorrentes.

### 13.1. Configurar o banco de testes

Os testes utilizam um banco de dados separado do ambiente de desenvolvimento.

Execute no MySQL utilizando uma conta administrativa:

```sql
-- cria o banco exclusivo de testes
CREATE DATABASE IF NOT EXISTS raizes_nordeste_test
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- cria o usuario exclusivo dos testes
-- substitua o valor indicado por uma senha segura
CREATE USER 'raizes_test'@'localhost'
    IDENTIFIED BY 'SUBSTITUA_POR_UMA_SENHA_SEGURA';

-- restringe as permissoes ao banco de testes
GRANT ALL PRIVILEGES ON raizes_nordeste_test.*
    TO 'raizes_test'@'localhost';
```

Caso o usuário já exista, utilize suas credenciais previamente configuradas.

Nunca utilize o banco de desenvolvimento ou produção como banco de testes.

### 13.2. Configurar as variáveis de testes

```powershell
# solicita a senha do banco de testes
$senhaTeste = Read-Host "Senha do usuario raizes_test" -AsSecureString

$env:RAIZES_TEST_DB_PASSWORD = [System.Net.NetworkCredential]::new(
    "", $senhaTeste
).Password

Remove-Variable senhaTeste

# gera uma chave JWT exclusiva para os testes
$chaveJwtTeste = New-Object byte[] 32
$gerador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$gerador.GetBytes($chaveJwtTeste)

$env:RAIZES_TEST_JWT_SECRET = [Convert]::ToBase64String($chaveJwtTeste)

# libera os recursos utilizados na geracao
$gerador.Dispose()
Remove-Variable chaveJwtTeste, gerador
```

O ambiente de testes utiliza as configurações presentes em `src/test/resources/application-test.properties`.

### 13.3. Executar os testes

```powershell
# executa a suite de testes automatizados
.\mvnw.cmd test
```

Para realizar uma compilação limpa e executar os testes:

```powershell
# remove os artefatos anteriores e executa os testes
.\mvnw.cmd clean test
```

Os relatórios de execução são gerados no diretório `target/surefire-reports`.

### 13.4. Resultados registrados

| Indicador | Resultado |
| --- | --- |
| Testes executados | 240 |
| Falhas | 0 |
| Erros | 0 |
| Testes ignorados | 0 |
| Resultado do build | BUILD SUCCESS |

Os resultados correspondem à execução de validação registrada durante o desenvolvimento do projeto.

A execução final dos testes automatizados foi realizada em 03/12/2026, utilizando o comando `.\mvnw.cmd clean test`, com compilação limpa e aprovação dos 240 testes.

- [Evidência da execução oficial dos testes automatizados](docs/evidencias/maven/execucao-oficial-240-testes.png)

## 14. Testes com Postman

A coleção Postman disponibilizada no repositório permite reproduzir cenários positivos e negativos da API REST.

### Executar a coleção

1. Inicie a aplicação e o banco de desenvolvimento.
2. Confirme a existência do administrador inicial.
3. Importe a coleção JSON no Postman.
4. Configure a variável `baseUrl` conforme as instruções da coleção.
5. Siga as orientações de preparação dos dados e autenticação.
6. Execute os cenários na ordem documentada.

As variáveis da coleção incluem tokens dos diferentes perfis e identificadores utilizados nos fluxos de teste.

Não compartilhe tokens válidos ou credenciais reais ao exportar coleções.

- [Instruções completas de execução](docs/postman/README.md)
- [Coleção Postman](docs/postman/RaizesNordeste.postman_collection.json)
- [Evidência da execução oficial](docs/evidencias/postman/execucao-oficial-43-testes.png)

A execução oficial registrada apresentou 43 validações aprovadas.

## 15. Segurança e proteção de dados

O projeto adota medidas técnicas destinadas à segurança da aplicação e à proteção de informações pessoais:

- Autenticação baseada em JWT.
- Hash de senhas utilizando BCrypt.
- Controle de acesso baseado em perfis.
- Verificação de permissões por unidade.
- Validação de dados de entrada.
- Padronização das respostas de erro.
- Separação entre entidades persistidas e contratos da API.
- Utilização de variáveis de ambiente para segredos.
- Registro e revogação de consentimentos.
- Auditoria de operações relevantes.
- Isolamento entre os bancos de desenvolvimento e testes.
- Controle transacional das operações críticas.

O repositório não deve armazenar senhas reais, tokens válidos, chaves JWT ou arquivos privados de configuração.

As medidas implementadas relacionadas à LGPD possuem finalidade acadêmica e não representam uma certificação de conformidade integral com a legislação.

## 16. Integridade e consistência das operações

As operações críticas utilizam mecanismos transacionais para preservar a consistência dos dados.

O processamento de um pagamento aprovado contempla a atualização do pedido, a baixa de estoque, o registro das movimentações, a persistência do pagamento, a auditoria e, quando aplicável, o crédito de pontos de fidelidade.

Em caso de falha transacional, as alterações relacionadas à operação são revertidas.

O projeto também utiliza bloqueios pessimistas em operações selecionadas para reduzir riscos de inconsistência decorrentes de acessos concorrentes.

Esses mecanismos foram validados por testes funcionais e de concorrência, dentro do escopo acadêmico estabelecido.

## 17. Documentação complementar

| Documento | Descrição |
| --- | --- |
| [Documentação técnica](docs/README.md) | Índice geral da documentação |
| [Casos de uso](docs/casos-de-uso.md) | Descrição de 13 casos de uso |
| [Regras de negócio](docs/regras-de-negocio.md) | Registro de 136 regras de negócio |
| [Promoções e campanhas](docs/promocoes-e-campanhas.md) | Modelagem conceitual e propostas de evolução |
| [Diagramas](docs/diagramas/README.md) | DER e diagramas UML |
| [Postman](docs/postman/README.md) | Configuração e execução da coleção |
| [Evidências](docs/evidencias/README.md) | Resultados registrados durante a validação |

## 18. Resultados do projeto

| Indicador | Quantidade |
| --- | --- |
| Migrations do banco de dados | 16 |
| Operações documentadas no OpenAPI | 45 |
| Perfis de acesso | 4 |
| Canais de atendimento | 5 |
| Casos de uso documentados | 13 |
| Regras de negócio documentadas | 136 |
| Diagramas produzidos | 11 |
| Testes automatizados aprovados | 240 |
| Validações Postman aprovadas | 43 |
| Evidências do Maven | 1 |
| Evidências do Postman | 1 |
| Evidências do Swagger | 13 |
| Evidências do MySQL | 8 |
| Evidências do GitHub | 15 |
| Total de imagens de evidências | 38 |

Os indicadores representam os resultados registrados durante o desenvolvimento e a validação do MVP.

## 19. Limitações e possibilidades de evolução

O projeto possui escopo acadêmico e não pretende representar uma solução comercial completa pronta para produção.

Entre as limitações e possibilidades de evolução estão:

- Integração com gateways de pagamento reais.
- Implementação de estornos e reembolsos.
- Reserva de estoque antes da aprovação do pagamento.
- Implementação de descontos reais e cupons de fidelidade.
- Desenvolvimento de um mecanismo completo de promoções e campanhas.
- Desenvolvimento de interfaces para aplicativos, totens e plataformas web.
- Ampliação dos mecanismos de privacidade e proteção de dados.
- Implementação de mecanismos adicionais de monitoramento e observabilidade.
- Implantação em infraestrutura de produção.
- Realização de testes de carga e desempenho em larga escala.

Os pagamentos e benefícios de fidelidade são simulados e não envolvem transações financeiras reais.

A identificação dos canais de atendimento é implementada no Back-end, sem representar a existência de interfaces independentes para cada canal.

As funcionalidades de promoções e campanhas foram documentadas conceitualmente, sem implementação de um mecanismo completo na API.

## 20. Referências técnicas

- [Documentação Java](https://docs.oracle.com/en/java/)
- [Spring Boot](https://docs.spring.io/spring-boot/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [MySQL](https://dev.mysql.com/doc/)
- [Apache Maven](https://maven.apache.org/guides/)
- [Springdoc OpenAPI](https://springdoc.org/)
- [PlantUML](https://plantuml.com/)
- [Postman](https://learning.postman.com/)
- [Lei Geral de Proteção de Dados Pessoais — Lei nº 13.709/2018](https://www.planalto.gov.br/ccivil_03/_ato2015-2018/2018/lei/l13709.htm)

## 21. Finalidade acadêmica

Projeto desenvolvido para aplicação prática dos conhecimentos de desenvolvimento Back-end, arquitetura de software, modelagem de dados, segurança, documentação técnica e testes de software.

**Raízes do Nordeste — API REST**

Repositório: https://github.com/amandytta/RaizesNordeste