CREATE TABLE solicitacao (
    id BIGSERIAL PRIMARY KEY,
    data_solicitacao TIMESTAMP NOT NULL,
    status VARCHAR(30) NOT NULL CHECK (status IN ('PENDENTE', 'APROVADA', 'REPROVADA', 'CANCELADA', 'CONCLUIDA')),
    justificativa TEXT,
    data_avaliacao TIMESTAMP,
    solicitante_id BIGINT NOT NULL REFERENCES usuario(id),
    avaliador_id BIGINT REFERENCES usuario(id),
    ponto_id BIGINT NOT NULL REFERENCES ponto_monitoramento(id)
);

CREATE TABLE solicitacao_uso (
    id BIGINT PRIMARY KEY REFERENCES solicitacao(id),
    data_uso DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fim TIME NOT NULL,
    data_liberacao TIMESTAMP
);
