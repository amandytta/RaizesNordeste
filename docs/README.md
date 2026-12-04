# Documentação Técnica — Raízes do Nordeste

Esta pasta reúne a documentação técnica e funcional do projeto Raízes do Nordeste, desenvolvido como parte de um projeto acadêmico de desenvolvimento Back-end.

A documentação complementa o código-fonte da aplicação e apresenta a modelagem do sistema, as funcionalidades implementadas, as regras de negócio, os fluxos operacionais e as evidências de validação da API REST.

## 1. Objetivos da documentação

A documentação foi elaborada com os seguintes objetivos:

- Apresentar a estrutura e o funcionamento do sistema.
- Registrar os requisitos e as regras de negócio implementadas.
- Demonstrar os relacionamentos entre as entidades do domínio.
- Identificar os atores e suas respectivas funcionalidades.
- Representar os principais fluxos de execução da aplicação.
- Facilitar a manutenção e a evolução do código-fonte.
- Permitir a reprodução dos testes da API.
- Apoiar a avaliação acadêmica e a apresentação técnica do projeto.

## 2. Organização da documentação

```text
docs/
├── README.md
├── casos-de-uso.md
├── regras-de-negocio.md
├── promocoes-e-campanhas.md
├── diagramas/
│   ├── README.md
│   ├── DER-RaizesNordeste.*
│   ├── UML-CasosDeUso-*
│   ├── UML-Classes-*
│   └── UML-Sequencia-*
├── postman/
│   ├── README.md
│   └── RaizesNordeste.postman_collection.json
└── evidencias/
    ├── README.md
    ├── github/
    ├── maven/
    ├── mysql/
    ├── postman/
    └── swagger/
```

Os caracteres `*` representam os diferentes arquivos e formatos disponibilizados para cada conjunto de diagramas.

## 3. Documentação funcional

| Documento | Descrição |
| --- | --- |
| [Casos de uso](casos-de-uso.md) | Descrição de 13 casos de uso, contemplando atores, fluxos, condições e comportamentos esperados. |
| [Regras de negócio](regras-de-negocio.md) | Registro de 136 regras relacionadas ao funcionamento, às validações, às permissões e às restrições do sistema. |
| [Promoções e campanhas](promocoes-e-campanhas.md) | Documentação conceitual das funcionalidades de promoções e campanhas, considerando possibilidades de evolução do sistema. |

## 4. Modelagem do sistema

A pasta [diagramas](diagramas/README.md) reúne as representações gráficas utilizadas para documentar a estrutura e o comportamento da aplicação.

### 4.1. Diagrama Entidade-Relacionamento (DER)

Representa a estrutura do banco de dados relacional, incluindo tabelas, atributos, chaves primárias, chaves estrangeiras e relacionamentos.

- [DER — Visualização PNG](diagramas/DER-RaizesNordeste.png)
- [DER — Visualização vetorial SVG](diagramas/DER-RaizesNordeste.svg)
- [Modelo editável do MySQL Workbench](diagramas/DER-RaizesNordeste.mwb)

### 4.2. Diagramas UML de casos de uso

Representam as interações entre os atores e as funcionalidades disponibilizadas pelo sistema.

| Diagrama | Visualização |
| --- | --- |
| Cliente | [PNG](diagramas/UML-CasosDeUso-Cliente.png) · [SVG](diagramas/UML-CasosDeUso-Cliente.svg) |
| Operacional | [PNG](diagramas/UML-CasosDeUso-Operacional.png) · [SVG](diagramas/UML-CasosDeUso-Operacional.svg) |
| Administrativo | [PNG](diagramas/UML-CasosDeUso-Administrativo.png) · [SVG](diagramas/UML-CasosDeUso-Administrativo.svg) |

### 4.3. Diagramas UML de classes

Representam as principais classes do domínio, seus atributos, relacionamentos, multiplicidades e tipos enumerados.

A modelagem foi organizada em uma visão geral e quatro visões específicas, facilitando a leitura e a compreensão dos diferentes módulos.

| Diagrama | Visualização |
| --- | --- |
| Domínio completo | [PNG](diagramas/UML-Classes-Dominio.png) · [SVG](diagramas/UML-Classes-Dominio.svg) |
| Usuários e unidades | [PNG](diagramas/UML-Classes-UsuariosUnidades.png) · [SVG](diagramas/UML-Classes-UsuariosUnidades.svg) |
| Catálogo e estoque | [PNG](diagramas/UML-Classes-CatalogoEstoque.png) · [SVG](diagramas/UML-Classes-CatalogoEstoque.svg) |
| Pedidos e pagamentos | [PNG](diagramas/UML-Classes-PedidosPagamentos.png) · [SVG](diagramas/UML-Classes-PedidosPagamentos.svg) |
| Privacidade, fidelidade e auditoria | [PNG](diagramas/UML-Classes-PrivacidadeFidelidadeAuditoria.png) · [SVG](diagramas/UML-Classes-PrivacidadeFidelidadeAuditoria.svg) |

### 4.4. Diagramas UML de sequência

Representam a interação entre os componentes da aplicação durante a execução dos principais fluxos de negócio.

| Diagrama | Visualização |
| --- | --- |
| Pedido e pagamento | [PNG](diagramas/UML-Sequencia-PedidoPagamento.png) · [SVG](diagramas/UML-Sequencia-PedidoPagamento.svg) |
| Movimentação de estoque | [PNG](diagramas/UML-Sequencia-MovimentacaoEstoque.png) · [SVG](diagramas/UML-Sequencia-MovimentacaoEstoque.svg) |

Os diagramas UML também possuem arquivos-fonte no formato PlantUML (`.puml`), permitindo sua edição e atualização.

Para diagramas maiores, recomenda-se a utilização dos arquivos no formato SVG, que permitem ampliar a visualização sem perda de qualidade.