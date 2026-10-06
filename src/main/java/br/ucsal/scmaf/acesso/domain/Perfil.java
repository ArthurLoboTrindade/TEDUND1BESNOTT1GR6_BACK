package br.ucsal.scmaf.acesso.domain;

public enum Perfil {
	ADMINISTRADOR, 
	COLABORADOR, 
	USUARIO;

	public String authority() {
		return "ROLE_" + name();
	}
}
