package br.ucsal.scmaf.core.domain;

import java.util.Map;

public interface Auditavel {

    String nomeEntidade();

    String identificador();

    Map<String, Object> estadoAtual();

}

