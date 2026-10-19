-- =====================================================================
-- V2.1 ? Ponto de monitoramento, equipamentos e softwares (frente C)
--
-- RF32, RN09 (nasce DISPONIVEL), RN21 (sigla unica), RF34/RN16 (equipamentos e
-- softwares; a obrigatoriedade para torre e posto e conferida na entidade).
--
-- A coluna uc_id nasce SEM FK e aceitando nulo porque a tabela da UC ainda nao
-- existe (mesmo padrao da coluna fiscal.unidade_conservacao_id da V1).
-- A migration da UC adiciona a FK e o NOT NULL (RN06), com ALTER TABLE.
-- =====================================================================

CREATE TABLE ponto (
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sigla                  VARCHAR(20)  NOT NULL,
    nome                   VARCHAR(120) NOT NULL,
    tipo                   VARCHAR(30)  NOT NULL,
    descricao              VARCHAR(500),
    capacidade             DOUBLE PRECISION,
    unidade_capacidade     VARCHAR(20),
    latitude               DOUBLE PRECISION,
    longitude              DOUBLE PRECISION,
    uc_id                  BIGINT,
    status_disponibilidade VARCHAR(15)  NOT NULL DEFAULT 'DISPONIVEL',
    motivo_inativacao      VARCHAR(30),
    data_cadastro          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status                 VARCHAR(10)  NOT NULL DEFAULT 'ATIVO',
    atualizado_em          TIMESTAMP,
    atualizado_por         BIGINT,
    CONSTRAINT uk_ponto_sigla           UNIQUE (sigla),
    CONSTRAINT ck_ponto_tipo            CHECK (tipo IN ('TRILHA_PESQUISA', 'TORRE_OBSERVACAO',
                                                        'VIVEIRO_FLORESTAL', 'POSTO_FISCALIZACAO')),
    CONSTRAINT ck_ponto_unidade         CHECK (unidade_capacidade IS NULL OR unidade_capacidade IN ('HECTARES', 'PESSOAS')),
    CONSTRAINT ck_ponto_latitude        CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_ponto_longitude       CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_ponto_disponibilidade CHECK (status_disponibilidade IN ('DISPONIVEL', 'INDISPONIVEL')),
    CONSTRAINT ck_ponto_motivo          CHECK (motivo_inativacao IS NULL OR motivo_inativacao IN
                                               ('MANUTENCAO', 'AREA_EMBARGADA', 'RECUPERACAO_AMBIENTAL', 'OUTRO')),
    CONSTRAINT ck_ponto_status          CHECK (status IN ('ATIVO', 'INATIVO')),
    CONSTRAINT fk_ponto_atualizador     FOREIGN KEY (atualizado_por) REFERENCES usuario (id)
);

CREATE TABLE equipamento (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ponto_id  BIGINT       NOT NULL,
    tipo      VARCHAR(30)  NOT NULL,
    descricao VARCHAR(255),
    CONSTRAINT ck_equipamento_tipo  CHECK (tipo IN ('CAMERA', 'SENSOR', 'ESTACAO_METEOROLOGICA', 'OUTRO')),
    CONSTRAINT fk_equipamento_ponto FOREIGN KEY (ponto_id) REFERENCES ponto (id) ON DELETE CASCADE
);

CREATE TABLE software (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ponto_id     BIGINT       NOT NULL,
    nome         VARCHAR(120),
    url_download VARCHAR(500),
    tipo_licenca VARCHAR(20),
    objetivo     VARCHAR(500),
    CONSTRAINT ck_software_licenca CHECK (tipo_licenca IS NULL OR tipo_licenca IN ('PROPRIETARIO', 'SOFTWARE_LIVRE')),
    CONSTRAINT fk_software_ponto   FOREIGN KEY (ponto_id) REFERENCES ponto (id) ON DELETE CASCADE
);

-- Especies ou atividades monitoradas por cada software (RF34).
CREATE TABLE software_especie (
    software_id BIGINT       NOT NULL,
    descricao   VARCHAR(120) NOT NULL,
    CONSTRAINT fk_especie_software FOREIGN KEY (software_id) REFERENCES software (id) ON DELETE CASCADE
);

CREATE INDEX ix_ponto_uc          ON ponto (uc_id);
CREATE INDEX ix_ponto_tipo        ON ponto (tipo);
CREATE INDEX ix_equipamento_ponto ON equipamento (ponto_id);
CREATE INDEX ix_software_ponto    ON software (ponto_id);
CREATE INDEX ix_especie_software  ON software_especie (software_id);
