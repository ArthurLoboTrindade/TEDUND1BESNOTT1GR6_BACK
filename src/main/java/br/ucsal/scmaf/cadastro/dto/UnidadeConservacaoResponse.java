package br.ucsal.scmaf.cadastro.dto;

import br.ucsal.scmaf.core.domain.StatusCadastro;

import java.time.LocalDateTime;

public record UnidadeConservacaoResponse(
        Long id,
        String sigla,
        String nome,
        ContatoDTO contato,
        ResponsavelDTO gestor,
        Long orgaoGestorId,
        LocalDateTime dataCadastro,
        StatusCadastro status) {
}