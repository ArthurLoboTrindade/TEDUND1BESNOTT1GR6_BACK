package br.ucsal.scmaf.auditoria.dto;

import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;

import java.time.LocalDate;

public record FiltroAuditoria(LocalDate inicio,
        LocalDate fim,
        Long usuarioId,
        String entidade,
        AcaoAuditoria acao) {

}
