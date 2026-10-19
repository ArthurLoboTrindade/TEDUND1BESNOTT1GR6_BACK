package br.ucsal.scmaf.cadastro.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CoordenadoriaRequest(
        @NotBlank @Size(max = 150) String nome,
        @Valid ResponsavelDTO nomeado) {
}