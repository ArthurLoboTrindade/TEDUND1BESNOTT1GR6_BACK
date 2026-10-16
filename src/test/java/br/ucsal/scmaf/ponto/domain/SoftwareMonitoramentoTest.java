package br.ucsal.scmaf.ponto.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.exception.RegraNegocioException;

class SoftwareMonitoramentoTest {

	private static DadosSoftware dados(String url, TipoLicenca licenca) {
		return new DadosSoftware("FaunaCam", url, licenca, "Contagem de aves");
	}

	@Test
	void criaComDadosEEspecies() {
		SoftwareMonitoramento software = new SoftwareMonitoramento(
				dados("https://exemplo.org/faunacam.zip", TipoLicenca.SOFTWARE_LIVRE),
				List.of("Arara-azul", "Tucano"));

		assertThat(software.getDados().getNome()).isEqualTo("FaunaCam");
		assertThat(software.getEspeciesAtividades()).containsExactly("Arara-azul", "Tucano");
	}

	@Test
	void ehSoftwareLivreConformeALicenca() {
		SoftwareMonitoramento livre = new SoftwareMonitoramento(
				dados("http://exemplo.org/a", TipoLicenca.SOFTWARE_LIVRE), List.of("Aves"));
		SoftwareMonitoramento proprietario = new SoftwareMonitoramento(
				dados("http://exemplo.org/b", TipoLicenca.PROPRIETARIO), List.of("Aves"));

		assertThat(livre.ehSoftwareLivre()).isTrue();
		assertThat(proprietario.ehSoftwareLivre()).isFalse();
	}

	@Test
	void urlQueNaoEHttpRecusa() {
		assertThatThrownBy(() -> new SoftwareMonitoramento(
				dados("ftp://exemplo.org/a", TipoLicenca.PROPRIETARIO), List.of("Aves")))
				.isInstanceOf(RegraNegocioException.class)
				.hasMessageContaining("http://");
	}

	@Test
	void semEspeciesRecusa() {
		assertThatThrownBy(() -> new SoftwareMonitoramento(
				dados("https://exemplo.org/a", TipoLicenca.PROPRIETARIO), List.of()))
				.isInstanceOf(RegraNegocioException.class)
				.hasMessageContaining("especie");
	}

	@Test
	void listaDeEspeciesNaoMudaPorFora() {
		List<String> original = new ArrayList<>(List.of("Aves"));
		SoftwareMonitoramento software = new SoftwareMonitoramento(
				dados("https://exemplo.org/a", TipoLicenca.SOFTWARE_LIVRE), original);

		original.add("Mamiferos");

		assertThat(software.getEspeciesAtividades()).containsExactly("Aves");
		assertThatThrownBy(() -> software.getEspeciesAtividades().add("Peixes"))
				.isInstanceOf(UnsupportedOperationException.class);
	}
}