
# Regras de Negócio — Raízes do Nordeste

## 1. Objetivo

Este documento apresenta as regras de negócio que orientam o
funcionamento da API REST Raízes do Nordeste, estabelecendo
condições, restrições e comportamentos esperados para as
funcionalidades implementadas no MVP.

As regras estão organizadas por domínio funcional e possuem
identificadores únicos para facilitar sua rastreabilidade
durante o desenvolvimento, os testes e a manutenção do sistema.

## 2. Cadastro e autenticação

| ID | Regra de negócio |
| --- | --- |
| RN01 | Cada usuário deve possuir um endereço de e-mail único. |
| RN02 | O e-mail deve ser normalizado antes do cadastro e da autenticação. |
| RN03 | As senhas devem ser armazenadas exclusivamente na forma de hash utilizando BCrypt. |
| RN04 | O cadastro público deve atribuir exclusivamente o perfil CLIENTE. |
| RN05 | Apenas usuários ativos podem utilizar funcionalidades protegidas. |
| RN06 | A autenticação deve utilizar tokens JWT com prazo de validade. |
| RN07 | Cada usuário deve possuir exatamente um perfil válido para operar no sistema. |
| RN08 | O acesso às funcionalidades protegidas deve respeitar o perfil e as permissões do usuário autenticado. |

## 3. Administração de usuários e unidades

| ID | Regra de negócio |
| --- | --- |
| RN09 | Os perfis disponíveis são ADMIN, GERENTE, ATENDENTE e CLIENTE. |
| RN10 | Apenas administradores podem cadastrar funcionários pela API. |
| RN11 | O cadastro administrativo de funcionários permite os perfis GERENTE e ATENDENTE. |
| RN12 | Um atendente pode possuir, no máximo, um vínculo ativo com uma unidade. |
| RN13 | Um gerente pode possuir vínculos ativos com múltiplas unidades. |
| RN14 | Administradores não precisam possuir vínculos com unidades para exercer suas permissões administrativas. |
| RN15 | Funcionários somente podem executar operações restritas a unidades nas quais possuem vínculo ativo. |
| RN16 | O vínculo entre um funcionário e uma unidade não pode ser duplicado. |
| RN17 | A desvinculação de um funcionário deve preservar o registro do vínculo, alterando sua situação para inativa. |
| RN18 | Unidades inativas não podem receber novas operações comerciais. |
| RN19 | Cada unidade deve possuir um CNPJ único. |

## 4. Catálogo de produtos

| ID | Regra de negócio |
| --- | --- |
| RN20 | Cada categoria deve possuir um nome único. |
| RN21 | Cada produto deve estar associado a uma categoria existente. |
| RN22 | Um produto pode ser comercializado em diferentes unidades. |
| RN23 | A associação entre produto e unidade deve ser única. |
| RN24 | O preço de comercialização deve ser definido individualmente para cada associação entre produto e unidade. |
| RN25 | O preço de comercialização deve ser maior que zero. |
| RN26 | O estoque deve ser controlado individualmente por produto e unidade. |
| RN27 | O estoque não pode apresentar saldo negativo. |
| RN28 | O cardápio público deve considerar a situação do produto e sua disponibilidade na unidade. |
| RN29 | O cadastro administrativo de unidades, categorias, produtos e associações entre produtos e unidades é restrito ao administrador. |
| RN30 | A consulta pública ao catálogo não exige autenticação. |

## 5. Pedidos e atendimento multicanal

| ID | Regra de negócio |
| --- | --- |
| RN31 | Todo pedido deve estar associado a uma unidade existente e ativa. |
| RN32 | O cadastro de pedidos exige autenticação. |
| RN33 | Todo pedido deve possuir pelo menos um item. |
| RN34 | A quantidade de cada item deve ser maior que zero. |
| RN35 | Os produtos de um pedido devem pertencer à unidade selecionada. |
| RN36 | Os produtos solicitados devem estar ativos e disponíveis para comercialização. |
| RN37 | O cadastro do pedido deve verificar a existência de estoque suficiente para os itens solicitados. |
| RN38 | Uma mesma associação entre produto e unidade não pode aparecer repetidamente na lista de itens do pedido. |
| RN39 | Os preços, subtotais e valores totais devem ser determinados pelo servidor, sem confiar em valores calculados pelo cliente da API. |
| RN40 | Cada item deve preservar o nome e o preço do produto utilizados no momento do cadastro do pedido. |
| RN41 | Todo pedido deve informar seu canal de origem. |
| RN42 | Os canais aceitos são APP, TOTEM, BALCAO, PICKUP e WEB. |
| RN43 | Todo novo pedido deve iniciar com o status AGUARDANDO_PAGAMENTO. |
| RN44 | O cadastro do pedido não realiza reserva antecipada nem baixa imediata de estoque. |
| RN45 | Clientes somente podem consultar e operar seus próprios pedidos, respeitando as operações permitidas ao perfil. |
| RN46 | Atendentes e gerentes somente podem operar pedidos das unidades às quais possuem acesso. |
| RN47 | Administradores podem consultar e operar pedidos de diferentes unidades, respeitando as demais regras de negócio. |

## 6. Pagamentos

| ID | Regra de negócio |
| --- | --- |
| RN48 | O pagamento deve estar associado a um pedido existente. |
| RN49 | Os métodos de pagamento disponíveis são PIX, CREDITO e DEBITO. |
| RN50 | O processamento financeiro do MVP deve utilizar um gateway simulado. |
| RN51 | O valor do pagamento deve corresponder ao valor total do pedido. |
| RN52 | Somente pedidos com status AGUARDANDO_PAGAMENTO podem receber novas tentativas de pagamento. |
| RN53 | Um pedido pode possuir múltiplas tentativas de pagamento, mas somente um pagamento aprovado. |
| RN54 | Cada tentativa processada deve possuir um código de transação único. |
| RN55 | Um pagamento recusado deve preservar o status AGUARDANDO_PAGAMENTO do pedido. |
| RN56 | Um pagamento recusado não deve provocar baixa de estoque nem concessão de pontos de fidelidade. |
| RN57 | Um pagamento aprovado deve alterar o status do pedido para RECEBIDO. |
| RN58 | Antes de concluir um pagamento aprovado, o sistema deve verificar novamente a disponibilidade e o saldo dos produtos envolvidos. |
| RN59 | A aprovação do pagamento deve realizar a baixa de estoque correspondente aos itens do pedido. |
| RN60 | Caso uma operação necessária à aprovação falhe, as alterações transacionais devem ser revertidas. |
| RN61 | O processamento simulado não realiza cobranças financeiras reais nem exige dados bancários ou de cartão. |

## 7. Status e cancelamento de pedidos

Os estados disponíveis para um pedido são:

- AGUARDANDO_PAGAMENTO;
- RECEBIDO;
- EM_PREPARO;
- PRONTO;
- CONCLUIDO;
- CANCELADO.

| ID | Regra de negócio |
| --- | --- |
| RN62 | A transição de AGUARDANDO_PAGAMENTO para RECEBIDO deve ocorrer mediante aprovação do pagamento. |
| RN63 | Um pedido recebido pode avançar para EM_PREPARO. |
| RN64 | Um pedido em preparo pode avançar para PRONTO. |
| RN65 | Um pedido pronto pode avançar para CONCLUIDO. |
| RN66 | As etapas operacionais do pedido não podem ser ignoradas ou executadas em ordem inversa. |
| RN67 | A atualização operacional de status é restrita aos perfis administrativos e operacionais autorizados. |
| RN68 | Somente pedidos com status AGUARDANDO_PAGAMENTO podem ser cancelados no MVP. |
| RN69 | O cancelamento de um pedido pendente não deve provocar movimentação de estoque, pois ainda não houve baixa. |
| RN70 | Pedidos concluídos ou cancelados não podem retornar ao fluxo normal de processamento. |

### 7.1 Fluxo principal

```mermaid
stateDiagram-v2
    [*] --> AGUARDANDO_PAGAMENTO
    AGUARDANDO_PAGAMENTO --> RECEBIDO: Pagamento aprovado
    AGUARDANDO_PAGAMENTO --> AGUARDANDO_PAGAMENTO: Pagamento recusado
    AGUARDANDO_PAGAMENTO --> CANCELADO: Cancelamento
    RECEBIDO --> EM_PREPARO
    EM_PREPARO --> PRONTO
    PRONTO --> CONCLUIDO
    CONCLUIDO --> [*]
    CANCELADO --> [*]
```

## 8. Controle e movimentação de estoque

| ID | Regra de negócio |
| --- | --- |
| RN71 | Toda movimentação deve estar associada a um produto cadastrado em uma unidade. |
| RN72 | A quantidade movimentada deve ser maior que zero. |
| RN73 | Movimentações de entrada devem aumentar o saldo disponível. |
| RN74 | Movimentações de saída devem reduzir o saldo disponível. |
| RN75 | Uma saída não pode resultar em estoque negativo. |
| RN76 | Movimentações manuais devem possuir uma justificativa. |
| RN77 | O histórico deve registrar a quantidade movimentada, o saldo anterior, o saldo posterior, o tipo e a data da operação. |
| RN78 | O registro manual de movimentações é restrito a administradores e gerentes autorizados. |
| RN79 | Atendentes podem consultar informações de estoque dentro de suas permissões, mas não registrar movimentações manuais. |
| RN80 | A baixa automática decorrente de pagamento aprovado deve manter a referência ao pedido correspondente. |
| RN81 | A atualização do saldo e o registro da movimentação devem ocorrer de maneira transacional. |
| RN82 | Operações concorrentes de alteração de estoque devem utilizar mecanismos de bloqueio para preservar a consistência dos saldos. |
| RN83 | O tipo AJUSTE está previsto na enumeração do domínio, mas não é permitido nas movimentações manuais do MVP. |

## 9. Privacidade e consentimentos — LGPD

| ID | Regra de negócio |
| --- | --- |
| RN84 | O sistema deve registrar consentimentos individualmente por usuário e finalidade. |
| RN85 | As finalidades de consentimento implementadas são MARKETING e FIDELIDADE. |
| RN86 | A concessão de consentimento deve estar associada à versão vigente do termo correspondente. |
| RN87 | O usuário deve poder revogar um consentimento anteriormente concedido. |
| RN88 | Uma revogação deve ser aceita mesmo quando o consentimento anterior estiver associado a uma versão antiga do termo. |
| RN89 | Novas decisões de consentimento devem preservar o histórico de decisões anteriores. |
| RN90 | A repetição de uma decisão equivalente para a mesma finalidade e versão deve ser rejeitada. |
| RN91 | A validade do consentimento deve considerar a decisão mais recente e a versão vigente do termo. |
| RN92 | Cada registro deve identificar a finalidade, a versão do termo, a decisão, a data e o canal de origem. |
| RN93 | Usuários somente podem consultar e gerenciar seus próprios consentimentos pela API disponibilizada para essa finalidade. |
| RN94 | A utilização das funcionalidades de fidelidade que concedem ou consomem pontos deve respeitar a existência de consentimento válido. |
| RN95 | Senhas e credenciais de autenticação não devem ser expostas nas respostas da API ou nos registros de auditoria. |

## 10. Programa de fidelidade

| ID | Regra de negócio |
| --- | --- |
| RN96 | O programa de fidelidade é destinado exclusivamente a usuários ativos com perfil CLIENTE. |
| RN97 | Cada cliente pode possuir, no máximo, uma conta de fidelidade. |
| RN98 | A concessão de pontos exige consentimento válido para a finalidade FIDELIDADE. |
| RN99 | Somente pagamentos aprovados de pedidos pertencentes a clientes elegíveis podem gerar pontos. |
| RN100 | Cada real inteiro pago corresponde a um ponto de fidelidade. |
| RN101 | A parte fracionária do valor pago não gera pontos. |
| RN102 | Um mesmo pedido não pode gerar créditos de fidelidade mais de uma vez. |
| RN103 | Pedidos associados a operadores internos não geram pontos para esses operadores. |
| RN104 | O saldo de pontos não pode ser negativo. |
| RN105 | O resgate exige consentimento válido e saldo suficiente. |
| RN106 | Cada resgate consome exatamente 100 pontos. |
| RN107 | Cada resgate representa um benefício simulado equivalente a R$ 5,00. |
| RN108 | O benefício simulado não produz desconto financeiro real sobre pedidos. |
| RN109 | A revogação do consentimento impede novos créditos e resgates, preservando o saldo e o histórico existentes. |
| RN110 | A concessão posterior de consentimento não gera créditos retroativos sobre pagamentos anteriores. |
| RN111 | Os pontos não possuem prazo de expiração no MVP. |
| RN112 | Clientes somente podem consultar o próprio saldo e histórico de fidelidade. |
| RN113 | Créditos e resgates devem registrar a quantidade de pontos, os saldos anterior e posterior, o motivo e a data da movimentação. |
| RN114 | A alteração do saldo e o registro da movimentação de fidelidade devem ocorrer de maneira transacional. |

### 10.1 Exemplos de pontuação

| Valor do pagamento aprovado | Pontos concedidos |
| --- | ---: |
| R$ 12,90 | 12 |
| R$ 25,50 | 25 |
| R$ 100,00 | 100 |
| R$ 150,99 | 150 |

Os exemplos pressupõem que o cliente atende a todos os
critérios de elegibilidade e possui consentimento válido.

## 11. Auditoria e rastreabilidade

| ID | Regra de negócio |
| --- | --- |
| RN115 | Operações relevantes devem gerar registros de auditoria conforme os eventos implementados. |
| RN116 | Os registros devem identificar a ação, a entidade envolvida, a data e, quando aplicável, o usuário responsável e o identificador do registro afetado. |
| RN117 | Os detalhes da auditoria devem conter apenas informações pertinentes à operação registrada. |
| RN118 | Senhas, hashes de senha, tokens e segredos de configuração não devem ser registrados nos detalhes de auditoria. |
| RN119 | A consulta aos registros de auditoria é restrita ao perfil ADMIN. |
| RN120 | A API não deve disponibilizar operações de edição ou exclusão dos registros de auditoria. |
| RN121 | A auditoria das operações de negócio implementadas deve participar da mesma transação da operação correspondente. |
| RN122 | Uma operação revertida não deve manter um registro de auditoria que indique incorretamente sua conclusão. |

## 12. Promoções e campanhas

As regras desta seção representam diretrizes conceituais
documentadas para uma evolução futura do sistema.

Não correspondem a funcionalidades automatizadas do MVP.

| ID | Regra de negócio prevista |
| --- | --- |
| RN123 | Campanhas promocionais devem possuir condições de aplicação claramente definidas. |
| RN124 | Promoções podem considerar períodos de vigência, produtos, unidades e canais de atendimento. |
| RN125 | Campanhas de marketing devem respeitar os consentimentos aplicáveis dos usuários. |
| RN126 | Benefícios promocionais devem possuir critérios de elegibilidade e utilização. |
| RN127 | A aplicação de benefícios deve preservar a consistência dos valores dos pedidos. |

O detalhamento conceitual está disponível no documento
[Promoções e campanhas](promocoes-e-campanhas.md).

## 13. Regras transversais da API

As regras desta seção complementam as regras de negócio
com requisitos técnicos aplicáveis aos diferentes módulos.

| ID | Regra |
| --- | --- |
| RN128 | Os dados recebidos pela API devem ser validados antes da execução das operações de negócio. |
| RN129 | As operações devem utilizar códigos HTTP compatíveis com seus resultados. |
| RN130 | As respostas de erro devem seguir uma estrutura JSON padronizada. |
| RN131 | As operações protegidas devem exigir autenticação e autorização compatíveis com o recurso solicitado. |
| RN132 | As consultas de listagem paginadas devem utilizar página inicial zero e tamanho padrão de 20 registros. |
| RN133 | O tamanho máximo permitido para uma página deve ser de 100 registros. |
| RN134 | Os parâmetros inválidos de paginação devem ser rejeitados. |
| RN135 | Operações que envolvem alterações dependentes devem preservar a consistência transacional. |
| RN136 | Restrições de unicidade, integridade referencial e demais restrições implementadas no banco de dados devem complementar as validações da aplicação. |

## 14. Limitações e delimitação do MVP

O escopo implementado contempla as funcionalidades
necessárias à demonstração dos principais processos
de negócio da rede Raízes do Nordeste.

As seguintes funcionalidades não integram o escopo
operacional do MVP:

- Integração com instituições financeiras e gateways reais;
- Cobranças, estornos e reembolsos financeiros reais;
- Cancelamento de pedidos com pagamento aprovado;
- Reserva antecipada de estoque;
- Aplicação automática de promoções e campanhas;
- Aplicação de descontos financeiros por pontos de fidelidade;
- Expiração automática de pontos;
- Interfaces gráficas específicas para aplicativos, totens,
  balcões e demais canais;
- Perfil de acesso independente para a equipe de cozinha;
- Plataforma completa de atendimento aos direitos dos
  titulares de dados pessoais;
- Infraestrutura externa de auditoria imutável.

O atendimento multicanal é representado pela identificação
do canal de origem dos pedidos e pelo compartilhamento
das regras de negócio da API REST.

O gateway de pagamento é simulado internamente para
demonstrar os fluxos de aprovação e recusa sem realizar
transações financeiras reais.

Os mecanismos de consentimento, segurança e auditoria
implementados contribuem para a proteção de dados e a
rastreabilidade, mas não representam, isoladamente,
uma certificação de conformidade integral com a LGPD.

## 15. Documentos relacionados

- [Especificação dos casos de uso](casos-de-uso.md)
- [Promoções e campanhas](promocoes-e-campanhas.md)
- [Diagramas de modelagem](diagramas/)
- [Coleção de testes Postman](postman/)
- [Evidências de testes](evidencias/)

## 16. Considerações finais

As regras de negócio apresentadas orientam a implementação
dos serviços, as validações da API, as restrições do banco
de dados e os cenários de testes do projeto.

A separação entre regras implementadas, requisitos técnicos
e funcionalidades previstas permite documentar o escopo
do MVP de maneira transparente, facilitando a manutenção
e futuras evoluções do sistema.
