package br.ucsal.scmaf.solicitacao.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

public record SolicitacaoInstalacaoResponseDTO(
        Long id,
        Long pontoId,
        String pontoSigla,
        String pontoNome,
        Long solicitanteId,
        String solicitanteNome,
        Set<TipoEquipamento> equipamentos,
        List<Software> softwares,
        StatusSolicitacao status,
        String justificativa,
        LocalDateTime dataSolicitacao,
        LocalDateTime dataInstalacao) {

    public record Software(String nome, String urlDownload, TipoLicenca tipoLicenca, String objetivo) {
    }

    /** Chamar dentro da transacao (ponto, solicitante e as duas colecoes sao LAZY). */
    public static SolicitacaoInstalacaoResponseDTO de(SolicitacaoInstalacao s) {
        return new SolicitacaoInstalacaoResponseDTO(
                s.getId(),
                s.getPonto().getId(), s.getPonto().getSigla(), s.getPonto().getNome(),
                s.getSolicitante().getId(), s.getSolicitante().getNome(),
                s.getEquipamentos(),
                s.getSoftwares().stream()
                        .map(d -> new Software(d.getNome(), d.getUrlDownload(), d.getTipoLicenca(), d.getObjetivo()))
                        .toList(),
                s.getStatus(), s.getJustificativa(), s.getDataSolicitacao(), s.getDataInstalacao());
    }
}
