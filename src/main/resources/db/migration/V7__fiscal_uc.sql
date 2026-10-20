-- =====================================================================
-- V7 - RN05: todo fiscal e vinculado a exatamente uma UC (ACESSO-005)
--
-- A coluna fiscal.unidade_conservacao_id nasceu na V1 sem FK e aceitando
-- nulo, porque a tabela da UC so passou a existir na V5.
--
-- ATENCAO: falha se houver fiscal sem UC ou com UC inexistente. Nos bancos
-- de desenvolvimento, recriar o banco antes (docker compose down -v) e
-- rodar scripts/dados-teste-dev.sql depois que o back subir.
-- =====================================================================

ALTER TABLE fiscal
    ADD CONSTRAINT fk_fiscal_uc FOREIGN KEY (unidade_conservacao_id) REFERENCES unidade_conservacao (id);

ALTER TABLE fiscal
    ALTER COLUMN unidade_conservacao_id SET NOT NULL;

COMMENT ON COLUMN fiscal.unidade_conservacao_id IS 'RN05: exatamente uma UC (FK e NOT NULL desde a V7).';