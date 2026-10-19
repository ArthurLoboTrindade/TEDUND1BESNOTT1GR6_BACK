CREATE TABLE log_auditoria (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    data_hora       TIMESTAMP NOT NULL,
    usuario_id      BIGINT,
    ip              VARCHAR(45),
    acao            VARCHAR(30),
    entidade        VARCHAR(150),
    entidade_id     VARCHAR(100),
    valor_anterior  TEXT,
    valor_novo      TEXT,

    CONSTRAINT fk_log_auditoria_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario (id),

    CONSTRAINT ck_log_auditoria_acao
        CHECK (acao IN (
            'LOGIN',
            'LOGIN_FALHA',
            'LOGOUT',
            'CRIACAO',
            'ALTERACAO',
            'INATIVACAO',
            'REATIVACAO',
            'EXCLUSAO',
            'APROVACAO',
            'REPROVACAO',
            'CANCELAMENTO',
            'LIBERACAO',
            'EMISSAO_RELATORIO'
        ))
);
CREATE INDEX ix_log_auditoria_data_hora
    ON log_auditoria (data_hora);

CREATE INDEX ix_log_auditoria_usuario
    ON log_auditoria (usuario_id);

CREATE INDEX ix_log_auditoria_entidade
    ON log_auditoria (entidade);

CREATE INDEX ix_log_auditoria_acao
    ON log_auditoria (acao);
    
    
    
    -- Impede alteração e exclusão dos registros de auditoria
    
  CREATE OR REPLACE FUNCTION impedir_alteracao_log_auditoria()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'Registros de auditoria são imutáveis';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_log_auditoria_immutavel
BEFORE UPDATE OR DELETE ON log_auditoria
FOR EACH ROW
EXECUTE FUNCTION impedir_alteracao_log_auditoria();