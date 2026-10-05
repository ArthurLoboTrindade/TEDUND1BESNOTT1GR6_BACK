package br.ucsal.scmaf.ponto.domain;

public enum TipoPonto {
	TRILHA_PESQUISA, 
	TORRE_OBSERVACAO, 
	VIVEIRO_FLORESTAL, 
	POSTO_FISCALIZACAO;

	public boolean exigeEquipamentos() {
		return this == TORRE_OBSERVACAO || this == POSTO_FISCALIZACAO;
	}
}
