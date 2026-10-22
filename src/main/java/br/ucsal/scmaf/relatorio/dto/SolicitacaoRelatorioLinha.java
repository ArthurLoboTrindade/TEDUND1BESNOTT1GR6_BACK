package br.ucsal.scmaf.relatorio.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

/**
 * Uma solicitacao (uso ou instalacao) nos relatorios RF46 e RF55.
 * USO: dataUso, horaInicio e horaFim. INSTALACAO: equipamentos (tipos) e softwares (nomes).
 * resultado: APROVADA (tambem quando ja CONCLUIDA) ou REPROVADA; nulo nos demais status.
 */
public record SolicitacaoRelatorioLinha(
        Long id,
        String tipo,
        String pontoSigla,
        String solicitanteNome,
        LocalDate dataUso,
        LocalTime horaInicio,
        LocalTime horaFim,
        List<String> equipamentos,
        List<String> softwares,
        StatusSolicitacao status,
        String resultado,
        String justificativa,
        LocalDateTime dataSolicitacao,
        LocalDateTime dataAvaliacao) {
}