package br.ucsal.scmaf.solicitacao.dto;

import java.util.List;

/** RF44: uma lista de especies/atividades por software, na ordem da solicitacao. */
public record ConclusaoInstalacaoRequestDTO(List<List<String>> especiesPorSoftware) {
}