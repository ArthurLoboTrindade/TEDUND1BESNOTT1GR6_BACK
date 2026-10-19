package br.ucsal.scmaf.acesso.dto;

import java.time.LocalDateTime;
import java.util.List;

import br.ucsal.scmaf.acesso.domain.Contato;
import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.domain.StatusCadastro;

public record UsuarioResponse(
        Long id,
        String login,
        String nome,
        String email,
        String telefone,
        List<Perfil> perfis,
        LocalDateTime dataCadastro,
        StatusCadastro status) {

    public static UsuarioResponse de(Usuario usuario) {
        Contato contato = usuario.getContato();
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNome(),
                contato == null ? null : contato.getEmail(),
                contato == null ? null : contato.getTelefone(),
                usuario.getPerfis().stream().sorted().toList(),
                usuario.getDataCadastro(),
                usuario.getStatus());
    }
}
