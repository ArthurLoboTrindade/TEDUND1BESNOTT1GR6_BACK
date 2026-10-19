package br.ucsal.scmaf.acesso.dto;

import java.util.Set;

import br.ucsal.scmaf.acesso.domain.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * senhaInicial: obrigatoria so no cadastro (conferido no service); ignorada no PUT,
 * porque a senha so muda pelo PUT /api/auth/senha (ACESSO-002).
 * O toString padrao de um record mostraria a senha; este a esconde (RNF21).
 */
public record UsuarioRequest(
        @NotBlank @Email @Size(max = 120) String login,
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 20) String telefone,
        @NotEmpty Set<@NotNull Perfil> perfis,
        @Size(min = 8, max = 72) String senhaInicial) {   // 72: limite do BCrypt

    @Override
    public String toString() {
        return "UsuarioRequest[login=" + login + ", nome=" + nome + ", perfis=" + perfis + ", senhaInicial=***]";
    }
}