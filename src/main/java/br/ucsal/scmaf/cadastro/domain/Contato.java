package br.ucsal.scmaf.cadastro.domain;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class Contato {

    @Email
    @Size(max = 120)
    private String email;

    @Size(max = 20)
    private String telefone;
}