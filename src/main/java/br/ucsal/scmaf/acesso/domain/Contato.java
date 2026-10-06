package br.ucsal.scmaf.acesso.domain;

import java.util.Objects;

import jakarta.persistence.Embeddable;

@Embeddable
public class Contato {

	private String email;
	private String telefone;

	protected Contato() {
	}

	public Contato(String email, String telefone) {
		this.email = email;
		this.telefone = telefone;
	}

	public String getEmail() {
		return email;
	}

	public String getTelefone() {
		return telefone;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Contato outro)) {
			return false;
		}
		return Objects.equals(email, outro.email) && Objects.equals(telefone, outro.telefone);
	}

	@Override
	public int hashCode() {
		return Objects.hash(email, telefone);
	}
}
