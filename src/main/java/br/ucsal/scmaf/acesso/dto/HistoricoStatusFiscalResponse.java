package br.ucsal.scmaf.acesso.dto;

import br.ucsal.scmaf.acesso.domain.HistoricoStatusFiscal;
import br.ucsal.scmaf.acesso.domain.MotivoInativacaoFiscal;
import br.ucsal.scmaf.core.domain.StatusCadastro;

import java.time.LocalDateTime;

public record HistoricoStatusFiscalResponse(
        Long id,
        StatusCadastro statusAnterior,
        StatusCadastro statusNovo,
        MotivoInativacaoFiscal motivo,
        String descricao,
        LocalDateTime data,
        Long registradoPor) {

    public static HistoricoStatusFiscalResponse de(HistoricoStatusFiscal h) {
        return new HistoricoStatusFiscalResponse(h.getId(), h.getStatusAnterior(), h.getStatusNovo(),
                h.getMotivo(), h.getDescricao(), h.getData(), h.getRegistradoPor());
    }
}
