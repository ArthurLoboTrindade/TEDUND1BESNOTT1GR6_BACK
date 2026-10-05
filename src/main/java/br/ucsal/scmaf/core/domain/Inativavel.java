package br.ucsal.scmaf.core.domain;

public interface Inativavel {

	void inativar(String motivo);

	void reativar();

	boolean podeSerExcluida();

}