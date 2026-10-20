package br.ucsal.scmaf.acesso.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/** As mesmas anotacoes que o @Valid do controller usa para devolver 400. */
class FiscalRequestTest {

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

    private static FiscalRequest pedido(String matricula, String email, String senha) {
        return new FiscalRequest(matricula, "Fulano", email, "71999990000", 1L, senha);
    }

    @Test
    void requisicaoCorretaNaoTemErros() {
        assertThat(validador.validate(pedido("F-9", "f@scmaf.local", "Inicial@2026"))).isEmpty();
    }

    @Test
    void senhaComMenosDe8EInvalida() {
        assertThat(validador.validate(pedido("F-9", "f@scmaf.local", "1234567"))).hasSize(1);
    }

    @Test
    void semMatriculaEComEmailInvalidoSaoInvalidos() {
        assertThat(validador.validate(pedido(" ", "nao-e-email", "Inicial@2026"))).hasSize(2);
    }

    @Test
    void toStringNaoMostraASenha() {
        assertThat(pedido("F-9", "f@scmaf.local", "Inicial@2026").toString())
                .doesNotContain("Inicial@2026")
                .contains("senhaInicial=***");
    }
}