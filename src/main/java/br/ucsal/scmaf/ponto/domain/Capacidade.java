package br.ucsal.scmaf.ponto.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public class Capacidade {
	private String valor;
	private UnidadeCapacidade unidade;
}
