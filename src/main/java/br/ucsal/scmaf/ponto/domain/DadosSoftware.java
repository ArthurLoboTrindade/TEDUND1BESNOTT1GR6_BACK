package br.ucsal.scmaf.ponto.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public class DadosSoftware {
	private String nome;
	private String urlDownload;
	private TipoLicenca tipoLicenca;
	private String objetivo;
}
