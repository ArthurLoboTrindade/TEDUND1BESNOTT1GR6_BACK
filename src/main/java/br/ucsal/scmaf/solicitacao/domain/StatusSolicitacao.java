package br.ucsal.scmaf.solicitacao.domain;

public enum StatusSolicitacao {

	PENDENTE, 
	APROVADA, 
	REPROVADA, 
	CANCELADA, 
	CONCLUIDA;

	public boolean podeIrPara(StatusSolicitacao novo) {
		if (novo == null) {
			return false;
		}

		return switch (this) {
		case PENDENTE -> novo == APROVADA || novo == REPROVADA || novo == CANCELADA;
		case APROVADA -> novo == CONCLUIDA;
		case REPROVADA, CANCELADA, CONCLUIDA -> false;
		};
	}

}