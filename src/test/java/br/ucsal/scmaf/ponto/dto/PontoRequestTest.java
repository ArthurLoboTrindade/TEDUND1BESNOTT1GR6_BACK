package br.ucsal.scmaf.ponto.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.domain.UnidadeCapacidade;
import br.ucsal.scmaf.ponto.dto.PontoRequest.CapacidadeDados;
import br.ucsal.scmaf.ponto.dto.PontoRequest.CoordenadasDados;
import br.ucsal.scmaf.ponto.dto.PontoRequest.EquipamentoDados;
import br.ucsal.scmaf.ponto.dto.PontoRequest.SoftwareDados;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/** Confere as anotacoes de validacao (as mesmas que o @Valid do controller usa para devolver 400). */
class PontoRequestTest {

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

    private static PontoRequest torre(double latitude, String url) {
        return new PontoRequest("TO-01", "Torre norte", TipoPonto.TORRE_OBSERVACAO, null,
                new CapacidadeDados(5.0, UnidadeCapacidade.PESSOAS),
                new CoordenadasDados(latitude, -38.5),
                List.of(new EquipamentoDados(TipoEquipamento.CAMERA, "Camera")),
                List.of(new SoftwareDados("FaunaCam", url, TipoLicenca.SOFTWARE_LIVRE, "Aves", List.of("Arara"))));
    }

    private static Set<String> camposInvalidos(PontoRequest request) {
        return validador.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    void requisicaoCorretaNaoTemErros() {
        assertThat(camposInvalidos(torre(-12.9, "https://exemplo.org/a"))).isEmpty();
    }

    @Test
    void latitudeForaDaFaixaEInvalida() {
        assertThat(camposInvalidos(torre(91.0, "https://exemplo.org/a")))
                .containsExactly("coordenadas.latitude");
    }

    @Test
    void urlQueNaoEHttpEInvalida() {
        assertThat(camposInvalidos(torre(-12.9, "ftp://exemplo.org/a")))
                .containsExactly("softwares[0].urlDownload");
    }

    @Test
    void siglaENomeEmBrancoSaoInvalidos() {
        PontoRequest semNome = new PontoRequest(" ", "", TipoPonto.TRILHA_PESQUISA, null,
                new CapacidadeDados(5.0, UnidadeCapacidade.HECTARES), new CoordenadasDados(0.0, 0.0),
                List.of(), List.of());

        assertThat(camposInvalidos(semNome)).containsExactlyInAnyOrder("sigla", "nome");
    }
}