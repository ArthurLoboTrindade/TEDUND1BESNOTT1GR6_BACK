-- =====================================================================
-- V8 - Area de Manejo (CAD-003, #39): RF17-RF20, RN04, RN20, RN21
--
-- Responsavel tecnico embutido (responsavel_*), sem login (QA-09).
-- area_manejo_tipo: agregacao N-N com tipo_manejo. Excluir a area apaga os
-- vinculos; excluir UC ou tipo de manejo com area vinculada e recusado pela FK (409).
-- =====================================================================

CREATE TABLE area_manejo (
                             id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             sigla                 VARCHAR(20)  NOT NULL,
                             descricao             VARCHAR(500),
                             responsavel_nome      VARCHAR(150) NOT NULL,
                             responsavel_cargo     VARCHAR(100),
                             responsavel_email     VARCHAR(120),
                             responsavel_telefone  VARCHAR(20),
                             uc_id                 BIGINT       NOT NULL,
                             data_cadastro         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             status                VARCHAR(10)  NOT NULL DEFAULT 'ATIVO',
                             atualizado_em         TIMESTAMP,
                             atualizado_por        BIGINT,
                             CONSTRAINT uk_area_manejo_sigla       UNIQUE (sigla),
                             CONSTRAINT ck_area_manejo_status      CHECK (status IN ('ATIVO', 'INATIVO')),
                             CONSTRAINT fk_area_manejo_uc          FOREIGN KEY (uc_id) REFERENCES unidade_conservacao (id),
                             CONSTRAINT fk_area_manejo_atualizador FOREIGN KEY (atualizado_por) REFERENCES usuario (id)
);
CREATE INDEX ix_area_manejo_uc ON area_manejo (uc_id);

CREATE TABLE area_manejo_tipo (
                                  area_id         BIGINT NOT NULL,
                                  tipo_manejo_id  BIGINT NOT NULL,
                                  CONSTRAINT pk_area_manejo_tipo      PRIMARY KEY (area_id, tipo_manejo_id),
                                  CONSTRAINT fk_area_manejo_tipo_area FOREIGN KEY (area_id)        REFERENCES area_manejo (id) ON DELETE CASCADE,
                                  CONSTRAINT fk_area_manejo_tipo_tipo FOREIGN KEY (tipo_manejo_id) REFERENCES tipo_manejo (id)
);