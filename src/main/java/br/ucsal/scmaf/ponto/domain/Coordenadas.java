package br.ucsal.scmaf.ponto.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public class Coordenadas {
	private String latitude;
	private String longitude;
}
