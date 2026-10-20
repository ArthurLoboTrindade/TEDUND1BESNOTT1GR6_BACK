package br.ucsal.scmaf.cadastro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResponsavelDTO(
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 100) String cargo,
        @Email @Size(max = 120) String email,
        @Size(max = 20) String telefone) {
}
