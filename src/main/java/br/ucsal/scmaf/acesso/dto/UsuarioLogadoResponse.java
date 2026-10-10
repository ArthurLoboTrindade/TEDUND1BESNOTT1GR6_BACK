package br.ucsal.scmaf.acesso.dto;

import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;

import java.util.Set;

/** O que o front recebe sobre quem esta logado. Nunca inclui senha nem hash. */
public record UsuarioLogadoResponse(Long id, String nome, String login, Set<String> perfis) {

    public static UsuarioLogadoResponse de(UsuarioAutenticado usuario) {
        return new UsuarioLogadoResponse(
                usuario.getId(), usuario.getNome(), usuario.getUsername(), usuario.getPerfis());
    }
}