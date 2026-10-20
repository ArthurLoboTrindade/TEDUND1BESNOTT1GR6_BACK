-- =====================================================================
-- V5 - Orgao Ambiental Gestor, Coordenadoria e Unidade de Conservacao
--
-- CAD-001 (#20): RF07-RF12, RN01 (um diretor-geral), RN21 (sigla unica),
--                coordenadorias como composicao do OAG (RF08).
-- CAD-002 (#29): RF13-RF16, RN02 (um gestor), RN03 (toda UC pertence a um OAG),
--                RN21 (sigla unica).
--
-- Contato (email, telefone) e Responsavel (nome, cargo, email, telefone) sao
-- embutidos: diretor_*, gestor_* e nomeado_* seguem os @AttributeOverrides.
--
-- RF11/RF15: sem cascata no banco entre OAG e UC. Excluir um OAG com UC
-- vinculada e recusado pela FK (409). As FKs de ponto.uc_id e
-- fiscal.unidade_conservacao_id (RN05, RN06) entram nos cards do ponto e do fiscal.
-- =====================================================================

CREATE TABLE oag (
                     id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                     sigla             VARCHAR(20)  NOT NULL,
                     nome              VARCHAR(150) NOT NULL,
                     email             VARCHAR(120),
                     telefone          VARCHAR(20),
                     diretor_nome      VARCHAR(150) NOT NULL,
                     diretor_cargo     VARCHAR(100),
                     diretor_email     VARCHAR(120),
                     diretor_telefone  VARCHAR(20),
                     data_cadastro     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                     status            VARCHAR(10)  NOT NULL DEFAULT 'ATIVO',
                     atualizado_em     TIMESTAMP,
                     atualizado_por    BIGINT,
                     CONSTRAINT uk_oag_sigla       UNIQUE (sigla),
                     CONSTRAINT ck_oag_status      CHECK (status IN ('ATIVO', 'INATIVO')),
                     CONSTRAINT fk_oag_atualizador FOREIGN KEY (atualizado_por) REFERENCES usuario (id)
);

COMMENT ON TABLE oag IS 'Orgao Ambiental Gestor. RN01: exatamente um diretor-geral (diretor_nome obrigatorio).';

-- Parte do OAG (composicao): apagar o OAG apaga as coordenadorias.
CREATE TABLE coordenadoria (
                               id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               oag_id            BIGINT       NOT NULL,
                               nome              VARCHAR(150) NOT NULL,
                               nomeado_nome      VARCHAR(150),
                               nomeado_cargo     VARCHAR(100),
                               nomeado_email     VARCHAR(120),
                               nomeado_telefone  VARCHAR(20),
                               CONSTRAINT fk_coordenadoria_oag FOREIGN KEY (oag_id) REFERENCES oag (id) ON DELETE CASCADE
);

-- O mesmo OAG nao repete nome de setor (ignorando maiusculas, como a entidade).
CREATE UNIQUE INDEX uk_coordenadoria_nome ON coordenadoria (oag_id, LOWER(nome));

CREATE TABLE unidade_conservacao (
                                     id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                     sigla             VARCHAR(20)  NOT NULL,
                                     nome              VARCHAR(150) NOT NULL,
                                     email             VARCHAR(120),
                                     telefone          VARCHAR(20),
                                     gestor_nome       VARCHAR(150) NOT NULL,
                                     gestor_cargo      VARCHAR(100),
                                     gestor_email      VARCHAR(120),
                                     gestor_telefone   VARCHAR(20),
                                     oag_id            BIGINT       NOT NULL,
                                     data_cadastro     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     status            VARCHAR(10)  NOT NULL DEFAULT 'ATIVO',
                                     atualizado_em     TIMESTAMP,
                                     atualizado_por    BIGINT,
                                     CONSTRAINT uk_unidade_conservacao_sigla       UNIQUE (sigla),
                                     CONSTRAINT ck_unidade_conservacao_status      CHECK (status IN ('ATIVO', 'INATIVO')),
                                     CONSTRAINT fk_unidade_conservacao_oag         FOREIGN KEY (oag_id) REFERENCES oag (id),
                                     CONSTRAINT fk_unidade_conservacao_atualizador FOREIGN KEY (atualizado_por) REFERENCES usuario (id)
);

COMMENT ON TABLE unidade_conservacao IS 'RN02: exatamente um gestor (gestor_nome obrigatorio). RN03: pertence a um OAG.';

CREATE INDEX ix_unidade_conservacao_oag ON unidade_conservacao (oag_id);