
# Especificação dos Casos de Uso — Raízes do Nordeste

## 1. Objetivo

Este documento complementa os diagramas UML de casos de uso do projeto
Raízes do Nordeste, descrevendo as principais funcionalidades da API REST,
seus fluxos de execução, condições, exceções e regras de negócio.

A documentação prioriza as funcionalidades críticas do MVP e considera
as regras implementadas na aplicação.

## 2. Atores do sistema

| Ator | Responsabilidade |
| --- | --- |
| Cliente | Consultar catálogo, realizar pedidos, efetuar pagamentos simulados, gerenciar consentimentos e utilizar a fidelidade. |
| Atendente | Operar pedidos e pagamentos e consultar informações da unidade autorizada. |
| Gerente | Acompanhar operações e gerenciar movimentações de estoque das unidades autorizadas. |
| Administrador | Administrar usuários, unidades, catálogo, operações e registros de auditoria. |
| Cozinha | Participar conceitualmente do fluxo de preparação dos pedidos. |
| Gateway de pagamento | Representar o processamento externo de pagamentos, simulado internamente no MVP. |

### 2.1. Considerações sobre os atores

O ator Cozinha não possui um perfil de acesso independente no MVP.
As operações de atualização do status de preparação são realizadas
pelos funcionários autorizados.

O gateway de pagamento é representado pelo componente interno
GatewayPagamentoMock, sem comunicação com instituições financeiras.

Os canais APP, TOTEM, BALCAO, PICKUP e WEB representam as origens
dos pedidos, não sendo necessário implementar interfaces gráficas
específicas para cada canal neste projeto de back-end.

## 3. Catálogo de casos de uso

| ID | Caso de uso |
| --- | --- |
| UC01 | Cadastrar cliente |
| UC02 | Autenticar usuário |
| UC03 | Gerenciar funcionários e vínculos |
| UC04 | Consultar cardápio por unidade |
| UC05 | Realizar pedido |
| UC06 | Processar pagamento simulado |
| UC07 | Atualizar status do pedido |
| UC08 | Cancelar pedido |
| UC09 | Registrar movimentação de estoque |
| UC10 | Gerenciar consentimentos |
| UC11 | Creditar pontos de fidelidade |
| UC12 | Resgatar benefício de fidelidade |
| UC13 | Consultar registros de auditoria |

## 4. Especificação dos casos de uso

### UC01 — Cadastrar cliente

**Ator principal:** Cliente.

**Objetivo:** Permitir o cadastro de um novo cliente na plataforma.

**Pré-condições:**

- O usuário deve informar os dados obrigatórios.
- O endereço de e-mail não deve estar cadastrado.

**Fluxo principal:**

1. O cliente informa nome, e-mail e senha.
2. A API valida os dados recebidos.
3. O sistema normaliza o nome e o e-mail.
4. O sistema verifica a disponibilidade do e-mail.
5. A senha é protegida por hash BCrypt.
6. O perfil CLIENTE é atribuído ao usuário.
7. O cadastro é persistido.
8. O sistema registra o evento de auditoria.
9. A API retorna HTTP 201 Created.

**Fluxos alternativos e exceções:**

- Dados obrigatórios ausentes ou inválidos: HTTP 400.
- E-mail já cadastrado: HTTP 409.
- Senha incompatível com os limites aceitos: HTTP 400.

**Pós-condições:**

- O cliente encontra-se cadastrado.
- A senha original não é armazenada nem retornada.
- O evento de cadastro encontra-se registrado na auditoria.

**Regras de negócio:**

- O e-mail deve ser único.
- O cadastro público atribui exclusivamente o perfil CLIENTE.
- O usuário não pode escolher privilégios administrativos.

### UC02 — Autenticar usuário

**Atores:** Cliente, Atendente, Gerente e Administrador.

**Objetivo:** Permitir acesso autenticado às funcionalidades protegidas.

**Pré-condições:**

- O usuário deve possuir cadastro ativo.
- O usuário deve possuir credenciais válidas.

**Fluxo principal:**

1. O usuário informa e-mail e senha.
2. A API valida os dados recebidos.
3. O sistema verifica as credenciais.
4. O sistema gera um token JWT.
5. A API retorna HTTP 200 OK com os dados de autenticação.
6. O usuário utiliza o token Bearer nas requisições protegidas.

**Fluxos alternativos e exceções:**

- Dados inválidos: HTTP 400.
- Credenciais incorretas ou usuário inativo: HTTP 401.
- Token ausente, inválido ou expirado em rota protegida: HTTP 401.
- Perfil sem autorização para determinada operação: HTTP 403.

**Pós-condições:**

- O usuário possui um token válido para acessar as operações permitidas.

**Regras de negócio:**

- As senhas são protegidas por BCrypt.
- A autenticação utiliza JWT com validade de uma hora.
- A autorização considera o perfil e as permissões por unidade.
- A aplicação exige um perfil válido por usuário.
- O estado do usuário e seu perfil são revalidados nos acessos protegidos.

### UC03 — Gerenciar funcionários e vínculos

**Ator principal:** Administrador.

**Objetivo:** Controlar os funcionários e suas permissões operacionais
nas unidades da rede.

**Pré-condições:**

- O administrador deve estar autenticado.
- Os usuários e unidades envolvidos devem existir nas operações de vínculo.

**Fluxo principal:**

1. O administrador informa os dados do funcionário.
2. O sistema valida os dados e o perfil solicitado.
3. O funcionário é cadastrado com perfil ATENDENTE ou GERENTE.
4. O administrador solicita o vínculo com uma unidade.
5. O sistema verifica as restrições do perfil.
6. O vínculo é registrado ou reativado.
7. As operações relevantes são registradas na auditoria.

**Fluxos alternativos e exceções:**

- Dados inválidos: HTTP 400.
- Usuário sem autorização administrativa: HTTP 403.
- Usuário ou unidade inexistente: HTTP 404.
- E-mail duplicado ou conflito nas regras de vínculo: HTTP 409.

**Pós-condições:**

- O funcionário possui cadastro e, quando solicitado e permitido,
  vínculo com a unidade correspondente.

**Regras de negócio:**

- O atendente pode possuir no máximo um vínculo ativo.
- O gerente pode possuir vínculos ativos com múltiplas unidades.
- O administrador não necessita de vínculo para acesso administrativo.
- A desvinculação preserva o registro histórico por meio da inativação.
- Funcionários não podem acessar operações de unidades não autorizadas.

### UC04 — Consultar cardápio por unidade

**Atores:** Cliente, Atendente, Gerente e Administrador.

**Objetivo:** Apresentar os produtos disponíveis no catálogo de uma unidade.

**Pré-condições:**

- A unidade consultada deve existir e estar ativa.

**Fluxo principal:**

1. O usuário seleciona uma unidade.
2. A API consulta os produtos associados à unidade.
3. O sistema considera os critérios de atividade e disponibilidade.
4. A API retorna os produtos com seus respectivos preços e estoques.
5. O resultado é apresentado de forma paginada.

**Fluxos alternativos e exceções:**

- Unidade inexistente: HTTP 404.
- Parâmetros de paginação inválidos: requisição rejeitada.
- Ausência de produtos disponíveis: retorno de página vazia.

**Pós-condições:**

- O usuário recebe as informações do cardápio da unidade.
- Nenhuma alteração é realizada no estoque.

**Regras de negócio:**

- Cada unidade possui seu próprio preço e saldo de estoque por produto.
- Um produto não pode possuir associações duplicadas com a mesma unidade.
- A consulta ao cardápio não representa reserva de estoque.
- A existência de um produto no cardápio não garante saldo suficiente
  para uma compra.

### UC05 — Realizar pedido

**Atores:** Cliente, Atendente, Gerente e Administrador.

**Objetivo:** Registrar um pedido associado a uma unidade e a um canal
de atendimento.

**Pré-condições:**

- O usuário deve estar autenticado e ativo.
- A unidade deve existir e estar ativa.
- Os funcionários devem possuir autorização sobre a unidade.
- O pedido deve possuir pelo menos um item válido.

**Fluxo principal:**

1. O usuário informa a unidade, o canal de origem e os itens.
2. A API valida os dados recebidos.
3. O sistema verifica o perfil e as permissões do usuário.
4. O sistema consulta os produtos associados à unidade.
5. A disponibilidade e a quantidade de estoque são verificadas.
6. O sistema recupera os preços cadastrados.
7. Os subtotais e o valor total são calculados pela aplicação.
8. O pedido é registrado com status AGUARDANDO_PAGAMENTO.
9. Os itens são persistidos com nome e preço do momento da compra.
10. O sistema registra o evento de auditoria.
11. A API retorna HTTP 201 Created.

**Fluxos alternativos e exceções:**

- Campos obrigatórios ausentes ou quantidades inválidas: HTTP 400.
- Acesso não autorizado à unidade: HTTP 403.
- Unidade ou produto inexistente: HTTP 404.
- Estoque insuficiente: HTTP 409.
- Produto indisponível, item duplicado ou associação incompatível
  com a unidade: HTTP 409.

**Pós-condições:**

- O pedido e seus itens encontram-se persistidos.
- O pedido aguarda pagamento.
- O estoque permanece inalterado.
- A operação encontra-se registrada na auditoria.

**Regras de negócio:**

- O canal de origem é obrigatório.
- Os canais aceitos são APP, TOTEM, BALCAO, PICKUP e WEB.
- Os valores são calculados pelo servidor.
- Os itens devem pertencer à unidade selecionada.
- O cadastro não reserva nem reduz o estoque.
- Os clientes somente podem acessar seus próprios pedidos.
- Os funcionários respeitam as permissões por unidade.
- A API permite consultar pedidos com filtro por canal.

**Diagrama relacionado:** UML-Sequencia-PedidoPagamento.

### UC06 — Processar pagamento simulado

**Atores:** Cliente, Atendente, Gerente e Administrador.

**Participante secundário:** GatewayPagamentoMock.

**Objetivo:** Simular o processamento de um pagamento e integrar
seu resultado ao pedido, estoque, fidelidade e auditoria.

**Pré-condições:**

- O usuário deve estar autenticado e autorizado.
- O pedido deve existir.
- A unidade deve estar ativa.
- O pedido deve estar com status AGUARDANDO_PAGAMENTO.
- O pedido não deve possuir pagamento aprovado anteriormente.

**Fluxo principal — Pagamento aprovado:**

1. O usuário solicita o pagamento, informando método e resultado simulado.
2. O sistema recupera o pedido com bloqueio exclusivo.
3. O sistema valida o acesso, o status e os dados do pedido.
4. O gateway simula o processamento do pagamento.
5. O gateway retorna o resultado APROVADO e um código de transação.
6. O sistema bloqueia e revalida os registros de estoque envolvidos.
7. As quantidades adquiridas são descontadas do estoque.
8. As movimentações de saída são registradas.
9. O pedido passa para o status RECEBIDO.
10. O pagamento aprovado é persistido.
11. O sistema registra o evento de auditoria.
12. O sistema verifica a elegibilidade do cliente para receber pontos.
13. A transação é concluída.
14. A API retorna HTTP 201 Created.

**Fluxo alternativo — Pagamento recusado:**

1. O gateway retorna o resultado RECUSADO.
2. O sistema registra a tentativa de pagamento.
3. O pedido permanece AGUARDANDO_PAGAMENTO.
4. O estoque não sofre alterações.
5. Nenhum ponto de fidelidade é concedido.
6. O evento de recusa é registrado na auditoria.
7. A API retorna HTTP 201 Created com o pagamento RECUSADO.
8. Uma nova tentativa poderá ser realizada.

**Exceções:**

- Dados de pagamento inválidos: HTTP 400.
- Usuário sem autorização: HTTP 403.
- Pedido ou recurso necessário inexistente: HTTP 404.
- Pedido em status incompatível: HTTP 409.
- Tentativa de novo pagamento após aprovação: HTTP 409.
- Estoque insuficiente no momento da aprovação: HTTP 409.

**Pós-condições:**

- A tentativa de pagamento processada encontra-se registrada.
- Em caso de aprovação, o estoque é atualizado e o pedido é recebido.
- Em caso de recusa, o pedido permanece aguardando pagamento.
- Falhas transacionais impedem a confirmação parcial das alterações.

**Regras de negócio:**

- Os métodos disponíveis são PIX, CREDITO e DEBITO.
- Não são utilizados dados bancários ou números reais de cartão.
- O valor do pagamento é obtido a partir do pedido.
- Somente um pagamento aprovado é permitido por pedido.
- O bloqueio do pedido protege contra aprovações concorrentes.
- A baixa de estoque ocorre somente após aprovação simulada.
- Estoque, pagamento, pedido, fidelidade e auditoria participam
  da mesma transação de processamento.
- A prevenção de pagamentos aprovados duplicados não representa
  uma implementação completa de idempotência por chave de requisição.

**Diagrama relacionado:** UML-Sequencia-PedidoPagamento.

### UC07 — Atualizar status do pedido

**Atores:** Atendente, Gerente e Administrador.

**Objetivo:** Acompanhar a evolução operacional do pedido.

**Pré-condições:**

- O usuário deve estar autenticado e autorizado.
- O pedido deve existir.
- O pedido deve estar em um status compatível com a transição solicitada.

**Fluxo principal:**

1. O funcionário solicita a atualização do status.
2. O sistema recupera o pedido com bloqueio exclusivo.
3. O sistema verifica as permissões do usuário.
4. A transição solicitada é validada.
5. O novo status é persistido.
6. A alteração é registrada na auditoria.
7. A API retorna HTTP 200 OK.

**Fluxos alternativos e exceções:**

- Status inválido: HTTP 400.
- Acesso não autorizado: HTTP 403.
- Pedido inexistente: HTTP 404.
- Transição não permitida: HTTP 409.

**Pós-condições:**

- O pedido encontra-se no novo status permitido.
- A alteração encontra-se registrada na auditoria.

**Regras de negócio:**

- A sequência operacional permitida é:

  RECEBIDO → EM_PREPARO → PRONTO → CONCLUIDO.

- O status RECEBIDO é atribuído após pagamento aprovado.
- Não é permitido ignorar etapas da sequência operacional.
- O cliente não pode alterar diretamente o status de preparação.
- A atualização de status não realiza uma nova baixa de estoque.

### UC08 — Cancelar pedido

**Atores:** Cliente, Atendente, Gerente e Administrador.

**Objetivo:** Cancelar um pedido que ainda aguarda pagamento.

**Pré-condições:**

- O usuário deve estar autenticado e autorizado.
- O pedido deve existir.
- O pedido deve estar AGUARDANDO_PAGAMENTO.

**Fluxo principal:**

1. O usuário solicita o cancelamento.
2. O sistema recupera o pedido com bloqueio exclusivo.
3. O sistema valida o acesso e o status atual.
4. O pedido passa para CANCELADO.
5. O sistema registra o evento de auditoria.
6. A API retorna HTTP 200 OK.

**Fluxos alternativos e exceções:**

- Usuário sem autorização: HTTP 403.
- Pedido inexistente: HTTP 404.
- Pedido em status incompatível com cancelamento: HTTP 409.

**Pós-condições:**

- O pedido encontra-se cancelado.
- O estoque permanece inalterado.
- O cancelamento encontra-se registrado na auditoria.

**Regras de negócio:**

- Somente pedidos que aguardam pagamento podem ser cancelados.
- Pedidos cancelados não podem receber pagamentos.
- Estornos e reembolsos de pagamentos aprovados não fazem parte do MVP.

### UC09 — Registrar movimentação de estoque

**Atores:** Gerente e Administrador.

**Objetivo:** Registrar entradas e saídas manuais de produtos,
mantendo a rastreabilidade do estoque por unidade.

**Pré-condições:**

- O usuário deve estar autenticado e autorizado.
- A associação entre produto e unidade deve existir.
- A unidade deve estar ativa.
- A quantidade deve ser positiva.

**Fluxo principal:**

1. O usuário informa produto da unidade, tipo, quantidade e motivo.
2. A API valida os dados.
3. O sistema recupera o registro de estoque com bloqueio exclusivo.
4. As permissões sobre a unidade são verificadas.
5. O saldo anterior é recuperado.
6. Em uma entrada, a quantidade é adicionada ao estoque.
7. Em uma saída, a quantidade é subtraída após validação do saldo.
8. O novo saldo é persistido.
9. A movimentação é registrada com os saldos anterior e posterior.
10. O evento de auditoria é registrado.
11. A API retorna HTTP 201 Created.

**Fluxos alternativos e exceções:**

- Quantidade ou dados inválidos: HTTP 400.
- Perfil ou unidade sem autorização: HTTP 403.
- Associação inexistente: HTTP 404.
- Estoque insuficiente ou limite numérico excedido: HTTP 409.
- Tipo de movimentação não permitido: HTTP 409.

**Pós-condições:**

- O saldo do produto na unidade encontra-se atualizado.
- O histórico da movimentação encontra-se persistido.
- A operação encontra-se registrada na auditoria.

**Regras de negócio:**

- O estoque não pode ficar negativo.
- O motivo da movimentação é obrigatório.
- O atendente não pode registrar movimentações manuais.
- O tipo AJUSTE está previsto no enum, mas não é permitido no MVP.
- Saldo, histórico e auditoria são atualizados atomicamente.
- Pagamentos aprovados também geram movimentações automáticas de saída.

**Diagrama relacionado:** UML-Sequencia-MovimentacaoEstoque.

### UC10 — Gerenciar consentimentos

**Atores:** Cliente, Atendente, Gerente e Administrador.

**Objetivo:** Registrar e consultar decisões de consentimento
relacionadas ao tratamento de dados pessoais.

**Pré-condições:**

- O usuário deve estar autenticado e ativo.
- A finalidade do consentimento deve ser válida.

**Fluxo principal:**

1. O usuário informa a finalidade, versão do termo, decisão e origem.
2. O sistema valida os dados recebidos.
3. O sistema identifica a versão vigente do termo.
4. A decisão anterior é consultada.
5. O sistema verifica a validade e a existência de duplicidade.
6. Um novo registro de consentimento é persistido.
7. A operação é registrada na auditoria.
8. A API retorna HTTP 201 Created.

**Fluxo alternativo — Revogação:**

1. O usuário informa a decisão de não conceder consentimento.
2. O sistema registra a revogação.
3. Os registros anteriores são preservados.
4. As operações dependentes daquele consentimento deixam de ser autorizadas.

**Exceções:**

- Dados obrigatórios ausentes ou inválidos: HTTP 400.
- Usuário não autenticado: HTTP 401.
- Concessão vinculada a versão desatualizada: HTTP 409.
- Repetição de decisão equivalente: HTTP 409.

**Pós-condições:**

- A decisão encontra-se registrada com data, finalidade e versão.
- O histórico anterior permanece disponível.
- A situação atual pode ser consultada pelo próprio usuário.

**Regras de negócio:**

- As finalidades disponíveis são MARKETING e FIDELIDADE.
- O consentimento não é presumido.
- A concessão deve utilizar a versão vigente do termo.
- A revogação não elimina os registros anteriores.
- A validade considera a decisão mais recente e a versão vigente.
- A revogação de fidelidade impede novos créditos e resgates,
  sem excluir o saldo ou o histórico existente.

### UC11 — Creditar pontos de fidelidade

**Ator beneficiário:** Cliente.

**Responsável pela execução:** FidelidadeService.

**Objetivo:** Conceder pontos automaticamente após pagamento aprovado.

**Pré-condições:**

- O pagamento deve estar aprovado.
- O titular do pedido deve ser um cliente ativo.
- O cliente deve possuir consentimento válido para FIDELIDADE.
- O pedido não deve possuir crédito de fidelidade anterior.

**Fluxo principal:**

1. O processamento do pagamento solicita a concessão de pontos.
2. O sistema verifica a elegibilidade do titular do pedido.
3. O sistema calcula os pontos correspondentes ao valor pago.
4. A conta de fidelidade é recuperada ou criada.
5. Os pontos são adicionados ao saldo.
6. Uma movimentação do tipo CREDITO é registrada.
7. O evento é registrado na auditoria.
8. A operação é concluída na mesma transação do pagamento.

**Fluxos alternativos:**

- Pagamento recusado: nenhum crédito é realizado.
- Cliente sem consentimento válido: nenhum crédito é realizado.
- Titular do pedido não elegível: nenhum crédito é realizado.
- Pedido já creditado: nenhum crédito adicional é realizado.
- Valor insuficiente para gerar um ponto: nenhum crédito é realizado.

**Pós-condições:**

- Quando elegível, o cliente possui saldo atualizado e histórico do crédito.
- A ausência de elegibilidade não impede a conclusão do pagamento.

**Regras de negócio:**

- Cada real inteiro pago corresponde a um ponto.
- As frações do valor monetário são desconsideradas.
- Um pedido pode gerar no máximo um crédito de fidelidade.
- Não há concessão retroativa de pontos.
- O crédito não é disponibilizado por um endpoint manual.
- Falhas transacionais impedem a confirmação parcial do pagamento.

### UC12 — Resgatar benefício de fidelidade

**Ator principal:** Cliente.

**Objetivo:** Permitir a utilização dos pontos acumulados em um
benefício simulado.

**Pré-condições:**

- O cliente deve estar autenticado e ativo.
- O consentimento para FIDELIDADE deve estar válido.
- O saldo deve possuir pelo menos 100 pontos.

**Fluxo principal:**

1. O cliente solicita o resgate.
2. O sistema valida o perfil e o consentimento.
3. A conta de fidelidade é recuperada com bloqueio exclusivo.
4. O saldo disponível é verificado.
5. São descontados 100 pontos.
6. Uma movimentação do tipo RESGATE é registrada.
7. O evento é registrado na auditoria.
8. A API retorna HTTP 201 Created.

**Fluxos alternativos e exceções:**

- Usuário não autenticado: HTTP 401.
- Perfil não autorizado: HTTP 403.
- Consentimento inválido ou revogado: HTTP 409.
- Saldo insuficiente: HTTP 409.

**Pós-condições:**

- O saldo do cliente encontra-se reduzido em 100 pontos.
- O histórico registra o resgate.
- A operação encontra-se registrada na auditoria.

**Regras de negócio:**

- Cada resgate utiliza exatamente 100 pontos.
- O benefício representa simbolicamente R$ 5,00.
- Não existe aplicação de desconto monetário real no pedido.
- O saldo não pode ficar negativo.
- Os pontos não possuem expiração no MVP.
- O cliente somente pode acessar sua própria conta de fidelidade.

### UC13 — Consultar registros de auditoria

**Ator principal:** Administrador.

**Objetivo:** Permitir o acompanhamento de operações relevantes
registradas pelo sistema.

**Pré-condições:**

- O usuário deve estar autenticado.
- O usuário deve possuir perfil ADMIN.

**Fluxo principal:**

1. O administrador solicita a consulta de auditoria.
2. O sistema valida a autorização administrativa.
3. Os filtros e parâmetros de paginação são validados.
4. Os registros correspondentes são consultados.
5. A API retorna HTTP 200 OK.

**Fluxos alternativos e exceções:**

- Usuário não autenticado: HTTP 401.
- Perfil sem autorização: HTTP 403.
- Registro individual inexistente: HTTP 404.
- Filtros incompatíveis ou parâmetros inválidos: requisição rejeitada.
- Ausência de registros correspondentes: retorno de página vazia.

**Pós-condições:**

- O administrador recebe os registros autorizados.
- Nenhum registro de auditoria é alterado.

**Regras de negócio:**

- A consulta é exclusiva do administrador.
- Os eventos registram ação, entidade, identificador, responsável,
  data e detalhes relevantes.
- Senhas, tokens e credenciais não devem integrar os detalhes registrados.
- Os eventos de negócio são persistidos na mesma transação
  das operações auditadas.
- A API não disponibiliza operações de edição ou exclusão da auditoria.
- A auditoria do MVP não representa um sistema externo de logs
  invioláveis nem registra todas as tentativas de acesso malsucedidas.

## 5. Regras transversais

As seguintes regras são aplicáveis aos módulos da aplicação:

- Autenticação por JWT nas operações protegidas.
- Autorização por perfil e, quando aplicável, por unidade.
- Validação dos dados recebidos pela API.
- Padronização das respostas de erro.
- Utilização de códigos HTTP coerentes com o resultado das operações.
- Persistência relacional com integridade referencial.
- Controle transacional das operações críticas.
- Paginação das consultas de listagem.
- Proteção de credenciais e minimização da exposição de dados pessoais.

## 6. Delimitação do MVP

O projeto implementa os principais fluxos de cadastro, autenticação,
catálogo, pedidos, pagamentos simulados, estoque, consentimentos,
fidelidade e auditoria.

As promoções e campanhas são apresentadas conceitualmente no documento
[promocoes-e-campanhas.md](promocoes-e-campanhas.md).

Não fazem parte da implementação atual:

- Processamento de pagamentos financeiros reais.
- Estornos e reembolsos.
- Reserva antecipada de estoque.
- Motor automatizado de promoções e campanhas.
- Aplicação de descontos financeiros por pontos.
- Perfil independente para a equipe de cozinha.
- Interfaces gráficas específicas para cada canal de atendimento.

Essas delimitações preservam o foco acadêmico do projeto e permitem
demonstrar os fluxos críticos de uma API REST sem introduzir integrações
externas desnecessárias.

## 7. Documentação complementar

- [Diagramas UML e DER](diagramas/)
- [Coleção de testes Postman](postman/)
- [Evidências de testes](evidencias/)
- [Proposta de promoções e campanhas](promocoes-e-campanhas.md)

Os diagramas apresentam a estrutura e o comportamento do sistema,
enquanto esta especificação detalha as condições e regras que orientam
a execução das funcionalidades.
