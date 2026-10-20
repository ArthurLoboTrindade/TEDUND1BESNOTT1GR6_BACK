package br.ucsal.scmaf.cadastro.dto;

import java.time.LocalDateTime;
import java.util.Set;

import br.ucsal.scmaf.core.domain.StatusCadastro;

public record AreaManejoResponse(
        Long id,
        String sigla,
        String descricao,
        ResponsavelResponse responsavelTecnico,
        Long unidadeConservacaoId,
        Set<Long> tiposManejoIds,
        LocalDateTime dataCadastro,
        StatusCadastro status
) {
    public record ResponsavelResponse(
            String nome,
            String cargo,
            String email,
            String telefone
    ) {}
}
