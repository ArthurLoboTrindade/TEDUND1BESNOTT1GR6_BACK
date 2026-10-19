package br.ucsal.scmaf.cadastro.dto;

import br.ucsal.scmaf.cadastro.domain.TipoManejo;
import br.ucsal.scmaf.core.domain.StatusCadastro;

import java.time.LocalDateTime;

public record TipoManejoResponse(
        Long id,
        String nome,
        String descricao,
        LocalDateTime dataCadastro,
        StatusCadastro status) {

    public static TipoManejoResponse de(TipoManejo tipo) {
        return new TipoManejoResponse(
                tipo.getId(),
                tipo.getNome(),
                tipo.getDescricao(),
                tipo.getDataCadastro(),
                tipo.getStatus());
    }
}
