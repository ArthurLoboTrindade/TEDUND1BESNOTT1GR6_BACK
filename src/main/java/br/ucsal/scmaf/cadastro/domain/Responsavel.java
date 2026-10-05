package br.ucsal.scmaf.cadastro.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public class Responsavel {

	private String nome;
	private String cargo;
	private String email;
	private String telefone;

	public String getNome() {
		return nome;
	}
}
