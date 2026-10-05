package br.ucsal.scmaf.acesso.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public class Contato {
	private String email;
	private String telefone;

	public String getEmail() {
		return email;
	}

	public String getTelefone() {
		return telefone;
	}

}
