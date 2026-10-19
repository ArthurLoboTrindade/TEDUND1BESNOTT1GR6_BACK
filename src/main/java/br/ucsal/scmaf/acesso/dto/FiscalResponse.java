package br.ucsal.scmaf.acesso.dto;

import br.ucsal.scmaf.acesso.domain.Contato;
import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.domain.StatusCadastro;

import java.time.LocalDateTime;

public record FiscalResponse(
        Long id,
        String matricula,
        String nome,
        String email,
        String telefone,
        Long unidadeConservacaoId,
        Long usuarioId,
        LocalDateTime dataCadastro,
        StatusCadastro status) {

    public static FiscalResponse de(Fiscal fiscal) {
        Usuario usuario = fiscal.getUsuario();
        Contato contato = usuario.getContato();
        return new FiscalResponse(
                fiscal.getId(),
                fiscal.getMatricula(),
                usuario.getNome(),
                usuario.getLogin(),
                contato == null ? null : contato.getTelefone(),
                fiscal.getUnidadeConservacaoId(),
                usuario.getId(),
                fiscal.getDataCadastro(),
                fiscal.getStatus());
    }
}
