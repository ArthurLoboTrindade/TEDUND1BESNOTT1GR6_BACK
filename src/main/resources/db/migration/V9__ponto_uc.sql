-- =====================================================================
-- V9 - Vinculo do ponto de monitoramento com a UC
-- RN06: todo ponto pertence a exatamente uma UC (RNF17: integridade no banco).
--
-- Bancos de desenvolvimento antigos podem ter pontos com uc_id nulo.
-- Para nao travar o back nesses bancos, o NOT NULL so e aplicado quando nao ha
-- ponto sem UC. Num banco novo (como o da apresentacao) ele sempre e aplicado.
-- =====================================================================

ALTER TABLE ponto
    ADD CONSTRAINT fk_ponto_uc FOREIGN KEY (uc_id) REFERENCES unidade_conservacao (id);

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM ponto WHERE uc_id IS NULL) THEN
        RAISE NOTICE 'Ha pontos sem UC: NOT NULL nao aplicado. Recrie o banco (docker compose down -v).';
    ELSE
        ALTER TABLE ponto ALTER COLUMN uc_id SET NOT NULL;
    END IF;
END $$;