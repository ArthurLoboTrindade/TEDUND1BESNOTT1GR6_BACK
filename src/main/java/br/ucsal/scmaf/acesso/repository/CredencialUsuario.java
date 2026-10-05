package br.ucsal.scmaf.acesso.repository;

import java.util.Set;

public record CredencialUsuario(
        Long id,
        String login,
        String senhaHash,
        String nome,
        boolean ativo,
        Set<String> perfis) {

    @Override
    public String toString() {
        return "CredencialUsuario[id=" + id + ", login=" + login + ", ativo=" + ativo + ", perfis=" + perfis + "]";
    }
}