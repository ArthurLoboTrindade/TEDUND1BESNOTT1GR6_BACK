package br.ucsal.scmaf.acesso.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FiscalRequest(
        @NotBlank @Size(max = 30) String matricula,
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 20) String telefone,
        @NotNull Long unidadeConservacaoId,
        @Size(min = 8, max = 72) String senhaInicial) {   // 72: limite do BCrypt

    @Override
    public String toString() {
        return "FiscalRequest[matricula=" + matricula + ", nome=" + nome + ", email=" + email
                + ", unidadeConservacaoId=" + unidadeConservacaoId + ", senhaInicial=***]";
    }
}
