package br.ucsal.scmaf.acesso.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.Optional;

/**
 * PROVISORIO: sai no card do Fiscal (Bloco 2).
 *
 * Le direto das tabelas da V1 porque as entidades Usuario e Fiscal
 * dependem da EntidadeBase do CORE-1. Atencao: o ddl-auto: validate
 * NAO confere este SQL. Se uma migration mudar usuario, fiscal ou
 * usuario_perfil antes do card do Fiscal, ajuste aqui tambem.
 */
@Repository
public class CredencialJdbcRepository implements CredencialRepository {

    private final JdbcClient jdbc;

    public CredencialJdbcRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<CredencialUsuario> buscarPorLogin(String login) {
        return jdbc.sql("""
                SELECT u.id, u.login, u.senha_hash, u.nome, u.status, f.status AS status_fiscal
                  FROM usuario u
                  LEFT JOIN fiscal f ON f.usuario_id = u.id
                 WHERE u.login = :login
                """)
                .param("login", login)
                .query((rs, numeroLinha) -> {
                    String statusFiscal = rs.getString("status_fiscal");
                    boolean ativo = "ATIVO".equals(rs.getString("status"))
                            && (statusFiscal == null || "ATIVO".equals(statusFiscal));
                    return new Linha(rs.getLong("id"), rs.getString("login"),
                            rs.getString("senha_hash"), rs.getString("nome"), ativo);
                })
                .optional()
                .map(linha -> new CredencialUsuario(
                        linha.id(), linha.login(), linha.senhaHash(), linha.nome(), linha.ativo(),
                        new HashSet<>(jdbc.sql("SELECT perfil FROM usuario_perfil WHERE usuario_id = :id")
                                .param("id", linha.id())
                                .query(String.class)
                                .list())));
    }

    private record Linha(Long id, String login, String senhaHash, String nome, boolean ativo) {
        @Override
        public String toString() {
            return "Linha[id=" + id + ", login=" + login + "]";
        }
    }
}