-- =====================================================================
-- V10 - Solicitacao de instalacao (INST-001, #40): RF52-RF54
--
-- Heranca JOINED: solicitacao_instalacao tem a mesma PK da solicitacao (V6).
-- QA-04 (21/10): ao menos um equipamento ou um software (regra na entidade).
-- Decisao 21/10: mais de um software por solicitacao (tabela propria).
-- data_instalacao e preenchida so na conclusao (RF44, INST-002).
-- =====================================================================

CREATE TABLE solicitacao_instalacao (
                                        id               BIGINT    PRIMARY KEY,
                                        data_instalacao  TIMESTAMP,
                                        CONSTRAINT fk_solicitacao_instalacao_solicitacao FOREIGN KEY (id) REFERENCES solicitacao (id) ON DELETE CASCADE
);

CREATE TABLE solicitacao_instalacao_equipamento (
                                                    solicitacao_id  BIGINT       NOT NULL,
                                                    tipo            VARCHAR(30)  NOT NULL,
                                                    CONSTRAINT pk_solicitacao_instalacao_equipamento PRIMARY KEY (solicitacao_id, tipo),
                                                    CONSTRAINT ck_solicitacao_instalacao_equipamento_tipo
                                                        CHECK (tipo IN ('CAMERA', 'SENSOR', 'ESTACAO_METEOROLOGICA', 'OUTRO')),
                                                    CONSTRAINT fk_solicitacao_instalacao_equipamento
                                                        FOREIGN KEY (solicitacao_id) REFERENCES solicitacao_instalacao (id) ON DELETE CASCADE
);

CREATE TABLE solicitacao_instalacao_software (
                                                 solicitacao_id  BIGINT        NOT NULL,
                                                 nome            VARCHAR(120)  NOT NULL,
                                                 url_download    VARCHAR(500)  NOT NULL,
                                                 tipo_licenca    VARCHAR(20)   NOT NULL,
                                                 objetivo        VARCHAR(500),
                                                 CONSTRAINT ck_solicitacao_instalacao_software_licenca
                                                     CHECK (tipo_licenca IN ('PROPRIETARIO', 'SOFTWARE_LIVRE')),
                                                 CONSTRAINT fk_solicitacao_instalacao_software
                                                     FOREIGN KEY (solicitacao_id) REFERENCES solicitacao_instalacao (id) ON DELETE CASCADE
);
CREATE INDEX ix_solicitacao_instalacao_software ON solicitacao_instalacao_software (solicitacao_id);