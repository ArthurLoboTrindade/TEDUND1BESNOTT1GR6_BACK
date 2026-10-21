-- =====================================================================
-- V9 - Vinculo do ponto de monitoramento com a UC
-- RN06: todo ponto pertence a exatamente uma UC (RNF17: integridade no banco).
--
-- ATENCAO: falha se houver ponto sem UC. Nos bancos de desenvolvimento,
-- recriar o banco antes (docker compose down -v) e rodar scripts/dados-teste-dev.sql.
-- =====================================================================

ALTER TABLE ponto
    ADD CONSTRAINT fk_ponto_uc FOREIGN KEY (uc_id) REFERENCES unidade_conservacao (id);

ALTER TABLE ponto
    ALTER COLUMN uc_id SET NOT NULL;