package br.ucsal.scmaf.auditoria.dto;

import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.domain.LogAuditoria;
import com.fasterxml.jackson.annotation.JsonRawValue;

import java.time.LocalDateTime;

public record LogAuditoriaResponse(
        Long id,
        LocalDateTime dataHora,
        Long usuarioId,
        String ip,
        AcaoAuditoria acao,
        String entidade,
        String entidadeId,

        @JsonRawValue
        String valorAnterior,

        @JsonRawValue
        String valorNovo
) {

    public static LogAuditoriaResponse de(LogAuditoria log) {
        return new LogAuditoriaResponse(
                log.getId(),
                log.getDataHora(),
                log.getUsuarioId(),
                log.getIp(),
                log.getAcao(),
                log.getEntidade(),
                log.getEntidadeId(),
                log.getValorAnterior(),
                log.getValorNovo()
        );
    }
}