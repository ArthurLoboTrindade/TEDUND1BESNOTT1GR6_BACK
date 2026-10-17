-- =====================================================================
-- V3 — Ajustes do modulo de acesso para as entidades JPA (ACESSO-001)
-- =====================================================================

ALTER TABLE fiscal ADD COLUMN atualizado_por BIGINT;
ALTER TABLE fiscal ADD CONSTRAINT fk_fiscal_atualizador
    FOREIGN KEY (atualizado_por) REFERENCES usuario (id);

ALTER TABLE historico_status_fiscal DROP CONSTRAINT fk_hist_fiscal;
ALTER TABLE historico_status_fiscal ADD CONSTRAINT fk_hist_fiscal
    FOREIGN KEY (fiscal_id) REFERENCES fiscal (id) ON DELETE RESTRICT;