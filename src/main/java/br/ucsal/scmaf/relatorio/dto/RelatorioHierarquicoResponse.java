package br.ucsal.scmaf.relatorio.dto;

import br.ucsal.scmaf.core.domain.StatusCadastro;

import java.time.LocalDateTime;
import java.util.List;

/** RF30 + RN24: OAG -> UC -> Areas de Manejo, com o emissor e a data e hora da emissao. */


public record RelatorioHierarquicoResponse(String emitidoPor, LocalDateTime emitidoEm, List<Orgao> orgaos) {

    public record Orgao(String sigla, String nome, StatusCadastro status, List<Unidade> unidades) {
    }

    public record Unidade(String sigla, String nome, StatusCadastro status, List<Area> areas) {
    }

    public record Area(String sigla, String descricao, StatusCadastro status, String responsavelTecnico,
                       List<String> tiposManejo) {
    }
}
