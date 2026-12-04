# Promoções e campanhas — Raízes do Nordeste

## 1. Objetivo

O módulo de promoções e campanhas tem como objetivo incentivar o consumo, fortalecer a fidelização dos clientes e permitir ações comerciais direcionadas às diferentes unidades e canais de atendimento da rede.

## 2. Escopo da entrega

Nesta versão do projeto, o módulo é apresentado de forma conceitual, conforme permitido pelo roteiro acadêmico.

O programa de fidelidade, o gerenciamento de consentimentos, o controle de estoque e a auditoria já possuem implementação própria e constituem a base para a futura integração com campanhas promocionais.

Não há aplicação de descontos promocionais reais nesta versão.

## 3. Tipos de campanhas previstas

- Campanhas sazonais, como promoções durante o período junino.
- Descontos percentuais sobre produtos selecionados.
- Descontos de valor fixo.
- Descontos progressivos conforme o valor da compra, a quantidade de produtos elegíveis ou a frequência de consumo.
- Combos promocionais.
- Campanhas exclusivas por unidade ou canal de atendimento.
- Campanhas destinadas aos participantes do programa de fidelidade.
- Campanhas segmentadas conforme o histórico e a frequência de consumo, respeitando os requisitos de privacidade.

## 4. Regras de negócio propostas

| Código | Regra de negócio |
|---|---|
| RN-PROM-01 | Toda promoção deverá possuir período de vigência definido. |
| RN-PROM-02 | Somente promoções ativas e dentro do período de vigência poderão ser aplicadas. |
| RN-PROM-03 | A promoção deverá respeitar as unidades, os produtos e os canais de atendimento elegíveis. |
| RN-PROM-04 | Produtos inativos, indisponíveis ou com estoque insuficiente não poderão ser vendidos por meio de promoções. |
| RN-PROM-05 | O desconto não poderá tornar o valor final do pedido negativo. |
| RN-PROM-06 | Os descontos deverão ser calculados pelo back-end, sem confiar nos valores enviados pelo cliente. |
| RN-PROM-07 | Na proposta inicial, não será permitido acumular múltiplas promoções no mesmo pedido. |
| RN-PROM-08 | Campanhas personalizadas que utilizem dados pessoais deverão exigir consentimento válido para a finalidade de marketing. |
| RN-PROM-09 | A revogação do consentimento deverá impedir novas ações de marketing personalizadas baseadas nesse consentimento. |
| RN-PROM-10 | A criação, alteração, desativação e aplicação de promoções deverão gerar registros de auditoria. |
| RN-PROM-11 | Somente usuários autorizados poderão administrar campanhas promocionais. |
| RN-PROM-12 | Os valores e descontos aplicados deverão ser preservados no histórico do pedido. |
| RN-PROM-13 | Os descontos progressivos deverão possuir faixas de elegibilidade e percentuais previamente definidos. |
| RN-PROM-14 | A aplicação de descontos progressivos deverá considerar a maior faixa elegível, sem acumular os percentuais das faixas anteriores. |

### 4.1. Exemplo conceitual de desconto progressivo

Uma campanha poderá estabelecer faixas de desconto conforme o valor dos produtos elegíveis no pedido.

| Valor elegível | Desconto |
|---|---:|
| Inferior a R$ 50,00 | 0% |
| De R$ 50,00 até R$ 99,99 | 5% |
| De R$ 100,00 até R$ 149,99 | 10% |
| A partir de R$ 150,00 | 15% |

Por exemplo, um pedido com R$ 120,00 em produtos elegíveis receberia um desconto de 10%, resultando no valor final de R$ 108,00, desde que atendesse às demais condições da campanha.

Os valores e percentuais apresentados são meramente ilustrativos e não representam políticas comerciais reais da rede.

Essa funcionalidade constitui uma proposta de evolução e não está implementada no MVP.

## 5. Fluxo de aplicação proposto

1. O cliente seleciona uma unidade e os produtos desejados.
2. O back-end identifica as promoções disponíveis.
3. O sistema verifica a vigência, a disponibilidade, o canal e os critérios de elegibilidade.
4. Quando necessário, verifica o consentimento do cliente.
5. O sistema calcula o desconto e o valor final do pedido.
6. O pedido registra os valores originais e os descontos aplicados.
7. O valor final é encaminhado ao serviço externo de pagamento.
8. Após a aprovação, são realizadas as movimentações de estoque e os registros correspondentes.
9. A operação é registrada na auditoria.

## 6. Modelagem futura

Para uma implementação posterior, propõe-se a criação das seguintes entidades:

| Entidade | Responsabilidade |
|---|---|
| Campanha | Armazenar nome, descrição, vigência e situação da campanha. |
| Promocao | Definir o tipo, o valor do desconto e os critérios de aplicação. |
| PromocaoUnidade | Identificar as unidades participantes. |
| PromocaoProduto | Identificar os produtos elegíveis. |
| PromocaoCanal | Definir os canais de atendimento participantes. |
| PedidoPromocao | Registrar a promoção e o desconto aplicado ao pedido. |
| PromocaoFaixa | Armazenar os limites de elegibilidade e os percentuais aplicáveis aos descontos progressivos. |

Essas entidades representam uma proposta de evolução e não fazem parte do modelo físico implementado nesta versão.

## 7. Endpoints futuros

| Método | Endpoint proposto | Finalidade |
|---|---|---|
| POST | /api/campanhas | Cadastrar campanha. |
| GET | /api/campanhas | Consultar campanhas. |
| PATCH | /api/campanhas/{id}/status | Alterar a situação de uma campanha. |
| POST | /api/promocoes | Cadastrar promoção. |
| GET | /api/promocoes/disponiveis | Consultar promoções elegíveis. |
| POST | /api/promocoes/simular | Simular a aplicação de um desconto. |

Os endpoints apresentados são exclusivamente conceituais e não estão disponíveis na API atual.

## 8. Segurança e LGPD

O módulo deverá reutilizar os mecanismos de autenticação JWT, autorização por perfil, gerenciamento de consentimentos e auditoria existentes no projeto.

Campanhas públicas e não personalizadas poderão ser disponibilizadas sem exigir adesão ao marketing personalizado.

A utilização de dados pessoais deverá respeitar a finalidade autorizada, a minimização dos dados e a revogação do consentimento, considerando a base legal aplicável.

Dados pessoais desnecessários, credenciais e informações sensíveis não deverão ser armazenados nos registros de auditoria.

## 9. Cenários de testes futuros

| Cenário | Resultado esperado |
|---|---|
| Promoção válida e elegível | Desconto calculado corretamente. |
| Promoção expirada | Aplicação rejeitada. |
| Unidade não participante | Aplicação rejeitada. |
| Canal não elegível | Aplicação rejeitada. |
| Estoque insuficiente | Venda impedida. |
| Campanha personalizada sem consentimento válido | Aplicação personalizada impedida. |
| Tentativa de administração sem autorização | Acesso negado. |
| Aplicação bem-sucedida de promoção | Registro de auditoria gerado. |
| Pedido abaixo da primeira faixa de desconto progressivo | Nenhum desconto progressivo aplicado. |
| Pedido elegível para desconto progressivo | Percentual correspondente à maior faixa elegível aplicado corretamente. |
| Tentativa de acumular percentuais de faixas progressivas | Acumulação impedida. |

## 10. Justificativa técnica

A implementação completa do módulo foi planejada para uma evolução posterior, priorizando nesta entrega os fluxos essenciais de pedidos, pagamentos simulados, estoque, segurança, fidelização, consentimentos e auditoria.

Essa decisão reduz a complexidade do MVP e permite concentrar os esforços na consistência das regras de negócio, na integridade dos dados e na qualidade dos testes automatizados.

A arquitetura em camadas permite a futura inclusão do módulo de promoções mediante a criação de entidades, migrations, repositórios, serviços e controladores específicos.

## 11. Referências

- Estudo de Caso — Rede Raízes do Nordeste: Tecnologia, Tradição e Escala.
- Roteiro da Atividade Prática — Projeto Back-end.
- Lei nº 13.709/2018 — Lei Geral de Proteção de Dados Pessoais (LGPD).