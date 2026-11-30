-- mantém o histórico das movimentações de pontos
CREATE TABLE movimentacao_fidelidade (

                                         id BIGINT NOT NULL AUTO_INCREMENT,

    -- identifica a conta de fidelidade movimentada
                                         fidelidade_id BIGINT NOT NULL,

    -- identifica o pedido responsável pelo crédito de pontos
    -- permanece nulo nas operações de resgate
                                         pedido_id BIGINT DEFAULT NULL,

    -- identifica se a operação representa crédito ou resgate
                                         tipo VARCHAR(20) NOT NULL,

    -- quantidade de pontos movimentados
                                         pontos BIGINT NOT NULL,

    -- registra o saldo antes e depois da operação
                                         saldo_anterior BIGINT NOT NULL,
                                         saldo_posterior BIGINT NOT NULL,

    -- descreve o motivo da movimentação
                                         motivo VARCHAR(255) NOT NULL,

    -- registra quando a movimentação ocorreu
                                         data_movimentacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                         PRIMARY KEY (id),

    -- impede que um mesmo pedido gere pontos mais de uma vez
                                         CONSTRAINT uk_movimentacao_fidelidade_pedido
                                             UNIQUE (pedido_id),

    -- relaciona a movimentação à conta de fidelidade
                                         CONSTRAINT fk_movimentacao_fidelidade_conta
                                             FOREIGN KEY (fidelidade_id) REFERENCES fidelidade(id),

    -- relaciona o crédito ao pedido correspondente
                                         CONSTRAINT fk_movimentacao_fidelidade_pedido
                                             FOREIGN KEY (pedido_id) REFERENCES pedido(id),

    -- restringe os tipos de movimentação permitidos
                                         CONSTRAINT chk_movimentacao_fidelidade_tipo
                                             CHECK (tipo IN ('CREDITO', 'RESGATE')),

    -- exige uma quantidade positiva de pontos
                                         CONSTRAINT chk_movimentacao_fidelidade_pontos
                                             CHECK (pontos > 0),

    -- impede saldos negativos no histórico
                                         CONSTRAINT chk_movimentacao_fidelidade_saldos
                                             CHECK (saldo_anterior >= 0 AND saldo_posterior >= 0),

    -- garante a consistência matemática de cada movimentação
                                         CONSTRAINT chk_movimentacao_fidelidade_operacao
                                             CHECK (
                                                 (
                                                     tipo = 'CREDITO'
                                                         AND pedido_id IS NOT NULL
                                                         AND saldo_posterior = saldo_anterior + pontos
                                                     )
                                                     OR
                                                 (
                                                     tipo = 'RESGATE'
                                                         AND pedido_id IS NULL
                                                         AND saldo_posterior = saldo_anterior - pontos
                                                     )
                                                 ),

    -- otimiza as consultas ao histórico de cada conta
                                         INDEX idx_movimentacao_fidelidade_historico
                                             (fidelidade_id, data_movimentacao, id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;