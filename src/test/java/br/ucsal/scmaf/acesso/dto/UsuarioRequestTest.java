package br.ucsal.scmaf.acesso.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.acesso.domain.Perfil;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/** As mesmas anotacoes que o @Valid do controller usa para devolver 400. */
class UsuarioRequestTest {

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

    private static UsuarioRequest pedido(String login, Set<Perfil> perfis, String senha) {
        return new UsuarioRequest(login, "Fulano", "71999990000", perfis, senha);
    }

    @Test
    void requisicaoCorretaNaoTemErros() {
        assertThat(validador.validate(pedido("f@scmaf.local", Set.of(Perfil.USUARIO), "Inicial@2026"))).isEmpty();
    }

    @Test
    void senhaComMenosDe8EInvalida() {
        assertThat(validador.validate(pedido("f@scmaf.local", Set.of(Perfil.USUARIO), "1234567")))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("senhaInicial");
    }

    @Test
    void semSenhaPassaNaValidacao() {
        // No PUT a senha nao vem; a obrigatoriedade no cadastro e conferida no service.
        assertThat(validador.validate(pedido("f@scmaf.local", Set.of(Perfil.USUARIO), null))).isEmpty();
    }

    @Test
    void emailInvalidoESemPerfilSaoInvalidos() {
        assertThat(validador.validate(pedido("nao-e-email", Set.of(), "Inicial@2026")))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("login", "perfis");
    }

    @Test
    void toStringNaoMostraASenha() {
        assertThat(pedido("f@scmaf.local", Set.of(Perfil.USUARIO), "Inicial@2026").toString())
                .doesNotContain("Inicial@2026");
    }
}