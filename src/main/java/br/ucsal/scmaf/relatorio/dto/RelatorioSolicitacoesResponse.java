package br.ucsal.scmaf.relatorio.dto;

import java.time.LocalDateTime;
import java.util.List;

/** RF55 + RN24: solicitacoes no relatorio, com o emissor e a data e hora de emissao. */
public record RelatorioSolicitacoesResponse(String emitidoPor, LocalDateTime emitidoEm,
                                            List<SolicitacaoRelatorioLinha> solicitacoes) {
}