package br.ucsal.scmaf.ponto.domain;

import java.util.ArrayList;
import java.util.List;

import br.ucsal.scmaf.core.exception.RegraNegocioException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/**
 * Software instalado num ponto (ERS C.3 e Apendice D).
 *
 * Composicao: so existe dentro de um PontoMonitoramento (a ligacao fica no ponto).
 * RF34: cada software tem URL de download, tipo de licenca, objetivo e a lista
 * de especies ou atividades monitoradas.
 * RNF15: a URL so e guardada, nunca baixada; precisa comecar com http:// ou https://.
 */
@Entity
@Table(name = "software")
public class SoftwareMonitoramento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Embedded
	private DadosSoftware dados;

	@ElementCollection
	@CollectionTable(name = "software_especie", joinColumns = @JoinColumn(name = "software_id"))
	@Column(name = "descricao", nullable = false, length = 120)
	private List<String> especiesAtividades = new ArrayList<>();

	protected SoftwareMonitoramento() {
	}

	public SoftwareMonitoramento(DadosSoftware dados, List<String> especiesAtividades) {
		if (dados == null) {
			throw new RegraNegocioException("Dados do software sao obrigatorios.");
		}
		if (!urlValida(dados.getUrlDownload())) {
			throw new RegraNegocioException("URL de download deve comecar com http:// ou https://.");
		}
		if (especiesAtividades == null || especiesAtividades.isEmpty()) {
			throw new RegraNegocioException("Informe ao menos uma especie ou atividade monitorada.");
		}
		this.dados = dados;
		this.especiesAtividades = new ArrayList<>(especiesAtividades);
	}

	private static boolean urlValida(String url) {
		if (url == null) {
			return false;
		}
		String minuscula = url.trim().toLowerCase();
		return minuscula.startsWith("http://") || minuscula.startsWith("https://");
	}

	public boolean ehSoftwareLivre() {
		return dados.getTipoLicenca() == TipoLicenca.SOFTWARE_LIVRE;
	}

	public Long getId() {
		return id;
	}

	public DadosSoftware getDados() {
		return dados;
	}

	/** Copia somente leitura: quem quiser mudar a lista passa pelo ponto. */
	public List<String> getEspeciesAtividades() {
		return List.copyOf(especiesAtividades);
	}
}