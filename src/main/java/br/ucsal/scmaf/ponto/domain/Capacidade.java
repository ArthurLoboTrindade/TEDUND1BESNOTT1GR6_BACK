package br.ucsal.scmaf.ponto.domain;

import java.util.Objects;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class Capacidade {

	private Double valor;

	@Enumerated(EnumType.STRING)
	private UnidadeCapacidade unidade;

	protected Capacidade() {
	}

	public Capacidade(Double valor, UnidadeCapacidade unidade) {
		this.valor = valor;
		this.unidade = unidade;
	}

	public Double getValor() {
		return valor;
	}

	public UnidadeCapacidade getUnidade() {
		return unidade;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Capacidade outra)) {
			return false;
		}
		return Objects.equals(valor, outra.valor) && unidade == outra.unidade;
	}

	@Override
	public int hashCode() {
		return Objects.hash(valor, unidade);
	}
}
