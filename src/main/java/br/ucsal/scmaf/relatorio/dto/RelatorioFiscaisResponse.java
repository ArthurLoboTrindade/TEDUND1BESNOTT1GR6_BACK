package br.ucsal.scmaf.relatorio.dto;

import br.ucsal.scmaf.core.domain.StatusCadastro;

import java.time.LocalDateTime;
import java.util.List;

/** RF31 + RN24: fiscais e suas UCs. Sem e-mail e telefone. */
public record RelatorioFiscaisResponse(String emitidoPor, LocalDateTime emitidoEm, List<Linha> fiscais) {

    public record Linha(String nome, String matricula, StatusCadastro status, String ucSigla, String ucNome) {
    }
}
