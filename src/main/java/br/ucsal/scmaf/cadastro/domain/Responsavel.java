package br.ucsal.scmaf.cadastro.domain;

import java.util.Objects;

import jakarta.persistence.Embeddable;

@Embeddable
public class Responsavel {

	private String nome;
	private String cargo;
	private String email;
	private String telefone;

	protected Responsavel() {
	}

	public Responsavel(String nome, String cargo, String email, String telefone) {
		this.nome = nome;
		this.cargo = cargo;
		this.email = email;
		this.telefone = telefone;
	}

	public String getNome() {
		return nome;
	}

	public String getCargo() {
		return cargo;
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
		if (!(o instanceof Responsavel outro)) {
			return false;
		}
		return Objects.equals(nome, outro.nome) && Objects.equals(cargo, outro.cargo)
				&& Objects.equals(email, outro.email) && Objects.equals(telefone, outro.telefone);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nome, cargo, email, telefone);
	}
}
