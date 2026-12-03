# Diagramas — Raízes do Nordeste

Esta pasta reúne os diagramas de modelagem do projeto Raízes do Nordeste, desenvolvidos para representar a estrutura do banco de dados, as funcionalidades do sistema, as classes de domínio e os principais fluxos de interação da API REST.

## 1. Diagrama Entidade-Relacionamento (DER)

O DER representa a estrutura relacional do banco de dados MySQL, incluindo tabelas, atributos, chaves primárias, chaves estrangeiras e relacionamentos.

| Diagrama | Visualização | Arquivo editável |
| --- | --- | --- |
| DER completo | [PNG](DER-RaizesNordeste.png) · [SVG](DER-RaizesNordeste.svg) | [MySQL Workbench](DER-RaizesNordeste.mwb) |

A estrutura contempla os módulos de usuários, perfis, unidades, catálogo, estoque, pedidos, pagamentos, consentimentos, fidelidade e auditoria.

## 2. Diagramas UML de casos de uso

Os diagramas de casos de uso representam as funcionalidades disponibilizadas pelo sistema e sua interação com os diferentes perfis de acesso.

Para facilitar a leitura, a modelagem foi dividida em três perspectivas.

| Diagrama | Visualização | Código-fonte |
| --- | --- | --- |
| Cliente | [PNG](UML-CasosDeUso-Cliente.png) · [SVG](UML-CasosDeUso-Cliente.svg) | [PlantUML](UML-CasosDeUso-Cliente.puml) |
| Operacional | [PNG](UML-CasosDeUso-Operacional.png) · [SVG](UML-CasosDeUso-Operacional.svg) | [PlantUML](UML-CasosDeUso-Operacional.puml) |
| Administrativo | [PNG](UML-CasosDeUso-Administrativo.png) · [SVG](UML-CasosDeUso-Administrativo.svg) | [PlantUML](UML-CasosDeUso-Administrativo.puml) |

### 2.1. Cliente

Representa as funcionalidades de cadastro, autenticação, consulta ao catálogo, realização de pedidos, pagamentos simulados, gerenciamento de consentimentos e participação no programa de fidelidade.

### 2.2. Operacional

Representa as funcionalidades dos atendentes e gerentes, considerando as permissões de acesso por unidade, o atendimento de pedidos, o processamento de pagamentos e o controle de estoque.

### 2.3. Administrativo

Representa as funcionalidades do administrador, incluindo o gerenciamento de usuários, funcionários, vínculos, unidades, catálogo, pedidos, estoque e consulta aos registros de auditoria.

As especificações textuais das funcionalidades estão disponíveis no documento de [Casos de uso](../casos-de-uso.md).

## 3. Diagramas UML de classes

Os diagramas de classes representam as entidades de domínio da aplicação, seus atributos, tipos de dados, relacionamentos, multiplicidades e enumerações.

Além da visão geral, foram elaborados quatro diagramas específicos para facilitar a análise dos módulos e a apresentação acadêmica.

| Diagrama | Visualização | Código-fonte |
| --- | --- | --- |
| Domínio completo | [PNG](UML-Classes-Dominio.png) · [SVG](UML-Classes-Dominio.svg) | [PlantUML](UML-Classes-Dominio.puml) |
| Usuários e unidades | [PNG](UML-Classes-UsuariosUnidades.png) · [SVG](UML-Classes-UsuariosUnidades.svg) | [PlantUML](UML-Classes-UsuariosUnidades.puml) |
| Catálogo e estoque | [PNG](UML-Classes-CatalogoEstoque.png) · [SVG](UML-Classes-CatalogoEstoque.svg) | [PlantUML](UML-Classes-CatalogoEstoque.puml) |
| Pedidos e pagamentos | [PNG](UML-Classes-PedidosPagamentos.png) · [SVG](UML-Classes-PedidosPagamentos.svg) | [PlantUML](UML-Classes-PedidosPagamentos.puml) |
| Privacidade, fidelidade e auditoria | [PNG](UML-Classes-PrivacidadeFidelidadeAuditoria.png) · [SVG](UML-Classes-PrivacidadeFidelidadeAuditoria.svg) | [PlantUML](UML-Classes-PrivacidadeFidelidadeAuditoria.puml) |

Os diagramas priorizam a modelagem do domínio. Controllers, services, repositories, DTOs e demais componentes técnicos não são apresentados integralmente nessa visão.

As classes identificadas com o estereótipo `«referência»` representam entidades ou enumerações detalhadas em outros diagramas.

## 4. Diagramas UML de sequência

Os diagramas de sequência representam o comportamento dinâmico da aplicação, demonstrando a comunicação entre os componentes durante a execução das principais operações.

| Diagrama | Visualização | Código-fonte |
| --- | --- | --- |
| Pedido e pagamento | [PNG](UML-Sequencia-PedidoPagamento.png) · [SVG](UML-Sequencia-PedidoPagamento.svg) | [PlantUML](UML-Sequencia-PedidoPagamento.puml) |
| Movimentação de estoque | [PNG](UML-Sequencia-MovimentacaoEstoque.png) · [SVG](UML-Sequencia-MovimentacaoEstoque.svg) | [PlantUML](UML-Sequencia-MovimentacaoEstoque.puml) |

### 4.1. Pedido e pagamento

Representa o cadastro do pedido, a validação dos itens, o cálculo do valor total, o processamento do pagamento simulado e os respectivos efeitos sobre o estoque, a fidelidade e a auditoria.

Também contempla cenários de aprovação, recusa, falhas de validação e rollback das operações transacionais.

### 4.2. Movimentação de estoque

Representa o registro de entradas e saídas de estoque, incluindo validação de permissões, bloqueio concorrente, verificação de saldo, atualização das quantidades e registro de auditoria.

## 5. Ferramentas utilizadas

- MySQL Workbench: elaboração e edição do DER.
- PlantUML: elaboração dos diagramas UML.
- IntelliJ IDEA: edição dos arquivos PlantUML.
- plantuml4idea: visualização e exportação dos diagramas UML.

## 6. Formatos disponibilizados

| Extensão | Finalidade |
| --- | --- |
| `.mwb` | Modelo editável no MySQL Workbench. |
| `.puml` | Código-fonte editável dos diagramas UML. |
| `.png` | Imagem para visualização e inclusão em documentos. |
| `.svg` | Imagem vetorial para visualização com ampliação sem perda de qualidade. |

Recomenda-se utilizar os arquivos SVG para analisar diagramas extensos e os diagramas específicos por módulo para apresentações e documentos acadêmicos.

## 7. Resumo da modelagem

| Tipo de diagrama | Quantidade |
| --- | ---: |
| Entidade-Relacionamento | 1 |
| UML de casos de uso | 3 |
| UML de classes | 5 |
| UML de sequência | 2 |
| **Total** | **11** |

Os 11 diagramas são disponibilizados em três formatos cada, totalizando 33 arquivos de modelagem.

## 8. Documentação relacionada

- [Casos de uso](../casos-de-uso.md)
- [Regras de negócio](../regras-de-negocio.md)
- [Promoções e campanhas](../promocoes-e-campanhas.md)
- [Índice da documentação](../README.md)
- [README principal do projeto](../../README.md)