-- V6 - Solicitacoes (heranca JOINED: solicitacao + solicitacao_uso)
CREATE TABLE solicitacao (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    data_solicitacao  TIMESTAMP   NOT NULL,
    status            VARCHAR(30) NOT NULL,
    justificativa     TEXT,
    data_avaliacao    TIMESTAMP,
    solicitante_id    BIGINT      NOT NULL,
    avaliador_id      BIGINT,
    ponto_id          BIGINT      NOT NULL,
    CONSTRAINT ck_solicitacao_status CHECK (status IN ('PENDENTE', 'APROVADA', 'REPROVADA', 'CANCELADA', 'CONCLUIDA')),
    CONSTRAINT fk_solicitacao_solicitante FOREIGN KEY (solicitante_id) REFERENCES usuario (id),
    CONSTRAINT fk_solicitacao_avaliador   FOREIGN KEY (avaliador_id)   REFERENCES usuario (id),
    CONSTRAINT fk_solicitacao_ponto       FOREIGN KEY (ponto_id)       REFERENCES ponto (id)
);
CREATE INDEX ix_solicitacao_ponto       ON solicitacao (ponto_id);
CREATE INDEX ix_solicitacao_solicitante ON solicitacao (solicitante_id);

CREATE TABLE solicitacao_uso (
<<<<<<< HEAD:src/main/resources/db/migration/V6__criar_tabelas_solicitacao.sql
    id BIGINT PRIMARY KEY REFERENCES solicitacao(id),
    data_uso DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fim TIME NOT NULL,
    data_liberacao TIMESTAMP
);
=======
    id              BIGINT    PRIMARY KEY,
    data_uso        DATE      NOT NULL,
    hora_inicio     TIME      NOT NULL,
    hora_fim        TIME      NOT NULL,
    data_liberacao  TIMESTAMP,
    CONSTRAINT fk_solicitacao_uso_solicitacao FOREIGN KEY (id) REFERENCES solicitacao (id) ON DELETE CASCADE,
    CONSTRAINT ck_solicitacao_uso_horario     CHECK (hora_fim > hora_inicio)
);
>>>>>>> cdb613d (Modificações de Solicitacoes de Uso):src/main/resources/db/migration/v6__criar_tabelas_solicitacao.sql
