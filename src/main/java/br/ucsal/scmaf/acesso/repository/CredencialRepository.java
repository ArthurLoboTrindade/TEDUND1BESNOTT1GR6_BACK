package br.ucsal.scmaf.acesso.repository;

import java.util.Optional;

public interface CredencialRepository {

    Optional<CredencialUsuario> buscarPorLogin(String login);
}