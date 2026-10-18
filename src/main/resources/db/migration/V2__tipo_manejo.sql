CREATE TABLE tipo_manejo (
                             id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             nome            VARCHAR(100) NOT NULL,
                             descricao       VARCHAR(500),
                             data_cadastro   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             status          VARCHAR(10)  NOT NULL DEFAULT 'ATIVO',
                             atualizado_em   TIMESTAMP,
                             atualizado_por  BIGINT,
                             CONSTRAINT uk_tipo_manejo_nome        UNIQUE (nome),
                             CONSTRAINT ck_tipo_manejo_status      CHECK (status IN ('ATIVO', 'INATIVO')),
                             CONSTRAINT fk_tipo_manejo_atualizador FOREIGN KEY (atualizado_por) REFERENCES usuario (id)
);