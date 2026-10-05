package br.ucsal.scmaf.acesso.domain;

import java.util.Set;
import br.ucsal.scmaf.core.domain.EntidadeBase;

public class Usuario extends EntidadeBase {

	private String login;
	private String senhaHash;
	private String nome;
	private Contato contato;
	private String cpf;
	private String instituicao;
	private Set<Perfil> perfis;

	public boolean possuiPerfil(Perfil p) {
		
	}

	public void adicionarPerfil(Perfil p) {
		
	}

	public void revogarPerfil(Perfil p) {
		
	}

	public void alterarSenha(String nova) {
	
	}
}
