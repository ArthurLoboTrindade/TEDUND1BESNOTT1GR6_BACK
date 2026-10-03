-- =====================================================================
-- V1 — Nucleo e modulo de acesso
--
-- Cobre: Usuario, perfis acumulaveis, Fiscal e seu historico de status.
--
-- =====================================================================


-- ---------------------------------------------------------------- usuario
-- Conta de acesso de qualquer perfil. Fiscal e composicao, nao heranca:
-- perfis sao acumulaveis e o JPA nao troca o tipo de um objeto persistido.
CREATE TABLE usuario (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    login           VARCHAR(120) NOT NULL,
    senha_hash      VARCHAR(100) NOT NULL,
    nome            VARCHAR(150) NOT NULL,
    email           VARCHAR(120),
    telefone        VARCHAR(20),
    data_cadastro   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status          VARCHAR(10)  NOT NULL DEFAULT 'ATIVO',
    atualizado_em   TIMESTAMP,
    atualizado_por  BIGINT,
    CONSTRAINT uk_usuario_login       UNIQUE (login),
    CONSTRAINT ck_usuario_status      CHECK (status IN ('ATIVO', 'INATIVO')),
    CONSTRAINT fk_usuario_atualizador FOREIGN KEY (atualizado_por) REFERENCES usuario (id)
);

COMMENT ON TABLE  usuario            IS 'Conta de acesso. RN21: login unico. RN23: inativo nao autentica.';
COMMENT ON COLUMN usuario.senha_hash IS 'BCrypt, fator 10 ou mais. RNF08: nunca em texto claro.';
COMMENT ON COLUMN usuario.data_cadastro IS 'RN22: gerada pelo servidor, nunca informada pelo cliente.';


-- --------------------------------------------------------- usuario_perfil
-- Perfis acumulaveis (RF04). Mapeado como @ElementCollection de enum.
CREATE TABLE usuario_perfil (
    usuario_id BIGINT      NOT NULL,
    perfil     VARCHAR(20) NOT NULL,
    CONSTRAINT pk_usuario_perfil      PRIMARY KEY (usuario_id, perfil),
    CONSTRAINT fk_usuario_perfil      FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_usuario_perfil_enum CHECK (perfil IN ('ADMINISTRADOR', 'COLABORADOR', 'USUARIO'))
);


-- ----------------------------------------------------------------- fiscal
-- Dados funcionais do colaborador.
-- A coluna unidade_conservacao_id nasce sem FK porque a tabela
-- unidade_conservacao so existe a partir da V2 — a constraint e
-- adicionada la, com ALTER TABLE.
CREATE TABLE fiscal (
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id             BIGINT       NOT NULL,
    matricula              VARCHAR(30)  NOT NULL,
    unidade_conservacao_id BIGINT,
    data_cadastro          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status                 VARCHAR(10)  NOT NULL DEFAULT 'ATIVO',
    atualizado_em          TIMESTAMP,
    CONSTRAINT uk_fiscal_usuario   UNIQUE (usuario_id),
    CONSTRAINT uk_fiscal_matricula UNIQUE (matricula),
    CONSTRAINT ck_fiscal_status    CHECK (status IN ('ATIVO', 'INATIVO')),
    CONSTRAINT fk_fiscal_usuario   FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

COMMENT ON COLUMN fiscal.unidade_conservacao_id IS 'RN05. FK adicionada na V2, quando a UC existir.';


-- ------------------------------------------------ historico_status_fiscal
-- Inativar fiscal exige motivo registrado. Trilha imutavel.
CREATE TABLE historico_status_fiscal (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fiscal_id       BIGINT      NOT NULL,
    status_anterior VARCHAR(10) NOT NULL,
    status_novo     VARCHAR(10) NOT NULL,
    motivo          VARCHAR(30),
    descricao       TEXT,
    data            TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    registrado_por  BIGINT,
    CONSTRAINT fk_hist_fiscal         FOREIGN KEY (fiscal_id)      REFERENCES fiscal (id) ON DELETE CASCADE,
    CONSTRAINT fk_hist_registrado_por FOREIGN KEY (registrado_por) REFERENCES usuario (id),
    CONSTRAINT ck_hist_status_ant     CHECK (status_anterior IN ('ATIVO', 'INATIVO')),
    CONSTRAINT ck_hist_status_novo    CHECK (status_novo     IN ('ATIVO', 'INATIVO')),
    CONSTRAINT ck_hist_motivo         CHECK (motivo IS NULL OR motivo IN
                                        ('AFASTAMENTO', 'DESLIGAMENTO', 'SUSPENSAO_CONTRATUAL', 'OUTRO'))
);


-- ---------------------------------------------------------------- indices
CREATE INDEX ix_usuario_status ON usuario (status);
CREATE INDEX ix_fiscal_uc      ON fiscal (unidade_conservacao_id);
CREATE INDEX ix_hist_fiscal    ON historico_status_fiscal (fiscal_id, data DESC);


-- --------------------------------------------------- administrador inicial
-- Sem este registro ninguem consegue entrar no sistema pela primeira vez.
--
--   login: admin@scmaf.local
--   senha: Scmaf@2026
--
-- TROQUE A SENHA NO PRIMEIRO ACESSO. Hash BCrypt com fator 10.
INSERT INTO usuario (login, senha_hash, nome, email, status)
VALUES (
    'admin@scmaf.local',
    '$2b$10$jlRB/QJfvQ2M7nG/oEeJHOUy.PgGHyjVGxyapaHzAK0GoVi5myKLC',
    'Administrador do sistema',
    'admin@scmaf.local',
    'ATIVO'
);

INSERT INTO usuario_perfil (usuario_id, perfil)
SELECT id, 'ADMINISTRADOR' FROM usuario WHERE login = 'admin@scmaf.local';
