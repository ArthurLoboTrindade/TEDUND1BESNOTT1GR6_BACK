package br.ucsal.scmaf.ponto.domain;

import java.util.Objects;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class DadosSoftware {

	private String nome;
	private String urlDownload;

	@Enumerated(EnumType.STRING)
	private TipoLicenca tipoLicenca;

	private String objetivo;

	protected DadosSoftware() {
	}

	public DadosSoftware(String nome, String urlDownload, TipoLicenca tipoLicenca, String objetivo) {
		this.nome = nome;
		this.urlDownload = urlDownload;
		this.tipoLicenca = tipoLicenca;
		this.objetivo = objetivo;
	}

	public String getNome() {
		return nome;
	}

	public String getUrlDownload() {
		return urlDownload;
	}

	public TipoLicenca getTipoLicenca() {
		return tipoLicenca;
	}

	public String getObjetivo() {
		return objetivo;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DadosSoftware outro)) {
			return false;
		}
		return Objects.equals(nome, outro.nome) && Objects.equals(urlDownload, outro.urlDownload)
				&& tipoLicenca == outro.tipoLicenca && Objects.equals(objetivo, outro.objetivo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nome, urlDownload, tipoLicenca, objetivo);
	}
}
