package br.ucsal.scmaf.cadastro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ContatoDTO(
        @Email @Size(max = 120) String email,
        @Size(max = 20) String telefone) {
}