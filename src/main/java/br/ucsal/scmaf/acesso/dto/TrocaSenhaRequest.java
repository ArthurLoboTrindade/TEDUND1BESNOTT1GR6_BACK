package br.ucsal.scmaf.acesso.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrocaSenhaRequest(
        @NotBlank @Size(max = 72) String senhaAtual,
        @NotBlank @Size(min = 8, max = 72) String novaSenha) {   // 72: limite do BCrypt

    @Override
    public String toString() {
        return "TrocaSenhaRequest[senhaAtual=***, novaSenha=***]";
    }
}
