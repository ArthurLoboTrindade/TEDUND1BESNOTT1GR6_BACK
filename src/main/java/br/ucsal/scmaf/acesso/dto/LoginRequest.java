package br.ucsal.scmaf.acesso.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST /api/auth/login.
 * O toString padrao de um record mostraria a senha; este a esconde.
 */
public record LoginRequest(
        @NotBlank @Size(max = 120) String login,
        @NotBlank @Size(max = 72) String senha) {   // 72: limite do BCrypt

    @Override
    public String toString() {
        return "LoginRequest[login=" + login + ", senha=***]";
    }
}