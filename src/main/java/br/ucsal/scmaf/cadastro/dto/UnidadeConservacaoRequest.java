package br.ucsal.scmaf.cadastro.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UnidadeConservacaoRequest(
        @NotBlank @Size(max = 20) String sigla,
        @NotBlank @Size(max = 150) String nome,
        @Valid ContatoDTO contato,
        @NotNull @Valid ResponsavelDTO gestor,
        @NotNull Long orgaoGestorId) {
}
