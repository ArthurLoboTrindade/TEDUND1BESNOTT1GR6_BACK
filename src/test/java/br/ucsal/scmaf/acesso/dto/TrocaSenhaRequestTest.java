package br.ucsal.scmaf.acesso.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class TrocaSenhaRequestTest {

    static ValidatorFactory fabrica;
    static Validator validador;

    @BeforeAll
    static void criarValidador() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void fecharValidador() {
        fabrica.close();
    }

    @Test
    void requisicaoCorretaNaoTemErros() {
        assertThat(validador.validate(new TrocaSenhaRequest("Antiga@2026", "Nova@2026"))).isEmpty();
    }

    @Test
    void novaSenhaCurtaEInvalida() {
        assertThat(validador.validate(new TrocaSenhaRequest("Antiga@2026", "1234567")))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("novaSenha");
    }

    @Test
    void camposEmBrancoSaoInvalidos() {
        assertThat(validador.validate(new TrocaSenhaRequest(" ", "")))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("senhaAtual", "novaSenha");
    }

    @Test
    void toStringNaoMostraSenhas() {
        String texto = new TrocaSenhaRequest("Antiga@2026", "Nova@2026").toString();
        assertThat(texto).doesNotContain("Antiga@2026").doesNotContain("Nova@2026");
    }
}
