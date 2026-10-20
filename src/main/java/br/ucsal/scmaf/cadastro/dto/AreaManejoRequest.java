package br.ucsal.scmaf.cadastro.dto;

import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AreaManejoRequest(
        @NotBlank
        @Size(max = 20)
        String sigla,

        @Size(max = 500)
        String descricao,

        @NotNull
        Long unidadeConservacaoId,

        @NotEmpty
        Set<@NotNull Long> tiposManejoIds,

        @NotNull
        @Valid
        ResponsavelRequest responsavelTecnico
) {
    public record ResponsavelRequest(
            @NotBlank
            @Size(max = 150)
            String nome,

            @Size(max = 100)
            String cargo,

            @Email
            @Size(max = 120)
            String email,

            @Size(max = 20)
            String telefone
    ) {}
}
