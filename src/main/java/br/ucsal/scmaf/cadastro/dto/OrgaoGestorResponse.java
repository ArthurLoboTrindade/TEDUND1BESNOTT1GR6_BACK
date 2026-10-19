package br.ucsal.scmaf.cadastro.dto;

import java.time.LocalDateTime;

import br.ucsal.scmaf.core.domain.StatusCadastro;

public record OrgaoGestorResponse(
        Long id,
        String sigla,
        String nome,
        ContatoDTO contato,
        ResponsavelDTO diretorGeral,
        LocalDateTime dataCadastro,
        StatusCadastro status) {
}