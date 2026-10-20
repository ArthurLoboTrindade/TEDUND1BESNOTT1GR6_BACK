package br.ucsal.scmaf.solicitacao.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

public record SolicitacaoUsoResponseDTO(
        Long id,
        Long pontoId,
        String pontoSigla,
        String pontoNome,
        Long solicitanteId,
        String solicitanteNome,
        LocalDate dataUso,
        LocalTime horaInicio,
        LocalTime horaFim,
        StatusSolicitacao status,
        String justificativa,
        LocalDateTime dataSolicitacao) {

    /** Chamar dentro da transacao (o ponto e o solicitante sao LAZY). */
    public static SolicitacaoUsoResponseDTO de(SolicitacaoUso s) {
        return new SolicitacaoUsoResponseDTO(
                s.getId(),
                s.getPonto().getId(), s.getPonto().getSigla(), s.getPonto().getNome(),
                s.getSolicitante().getId(), s.getSolicitante().getNome(),
                s.getDataUso(), s.getHoraInicio(), s.getHoraFim(),
                s.getStatus(), s.getJustificativa(), s.getDataSolicitacao());
    }
}
