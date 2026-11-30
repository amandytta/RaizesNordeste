-- armazena o saldo de pontos do programa de fidelidade
CREATE TABLE fidelidade (

                            id BIGINT NOT NULL AUTO_INCREMENT,

    -- identifica o cliente participante do programa
                            usuario_id BIGINT NOT NULL,

    -- armazena a quantidade de pontos disponíveis
                            saldo_pontos BIGINT NOT NULL DEFAULT 0,

    -- registra as datas de criação e atualização da conta
                            data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            data_atualizacao DATETIME DEFAULT NULL,

                            PRIMARY KEY (id),

    -- garante que cada usuário possua somente uma conta de fidelidade
                            CONSTRAINT uk_fidelidade_usuario
                                UNIQUE (usuario_id),

    -- relaciona a conta ao usuário cadastrado
                            CONSTRAINT fk_fidelidade_usuario
                                FOREIGN KEY (usuario_id) REFERENCES usuario(id),

    -- impede que o saldo de pontos seja negativo
                            CONSTRAINT chk_fidelidade_saldo
                                CHECK (saldo_pontos >= 0)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;