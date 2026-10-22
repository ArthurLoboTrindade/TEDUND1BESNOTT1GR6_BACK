package br.ucsal.scmaf.relatorio.dto;

import br.ucsal.scmaf.ponto.dto.PontoResponse;

import java.time.LocalDateTime;
import java.util.List;

/** RF46 + RN24: pontos da UC do fiscal, com o emissor e a data e hora de emissao. */
public record RelatorioPontosResponse(String emitidoPor, LocalDateTime emitidoEm, List<PontoResponse> pontos) {
}
