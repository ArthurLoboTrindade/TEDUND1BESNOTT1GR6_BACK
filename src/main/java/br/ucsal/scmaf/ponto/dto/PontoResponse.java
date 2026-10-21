package br.ucsal.scmaf.ponto.dto;

import java.time.LocalDateTime;
import java.util.List;

import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.ponto.domain.MotivoInativacaoPonto;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.StatusDisponibilidade;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.dto.PontoRequest.CapacidadeDados;
import br.ucsal.scmaf.ponto.dto.PontoRequest.CoordenadasDados;
import br.ucsal.scmaf.ponto.dto.PontoRequest.EquipamentoDados;
import br.ucsal.scmaf.ponto.dto.PontoRequest.SoftwareDados;

/** O que o front recebe. Reaproveita os formatos aninhados do PontoRequest. */
public record PontoResponse(
        Long id,
        String sigla,
        String nome,
        TipoPonto tipo,
        String descricao,
        CapacidadeDados capacidade,
        CoordenadasDados coordenadas,
        StatusDisponibilidade disponibilidade,
        MotivoInativacaoPonto motivoInativacao,
        Long unidadeConservacaoId,
        String unidadeConservacaoSigla,
        List<EquipamentoDados> equipamentos,
        List<SoftwareDados> softwares,
        LocalDateTime dataCadastro,
        StatusCadastro status) {

    /** A sigla vai pronta: o colaborador nao pode consultar /api/unidades-conservacao. */
    private static String siglaDaUc(PontoMonitoramento ponto) {
        return ponto.getUnidadeConservacao() == null ? null : ponto.getUnidadeConservacao().getSigla();
    }

    public static PontoResponse de(PontoMonitoramento ponto) {
        CapacidadeDados capacidade = ponto.getCapacidade() == null ? null
                : new CapacidadeDados(ponto.getCapacidade().getValor(), ponto.getCapacidade().getUnidade());
        CoordenadasDados coordenadas = ponto.getCoordenadas() == null ? null
                : new CoordenadasDados(ponto.getCoordenadas().getLatitude(), ponto.getCoordenadas().getLongitude());
        List<EquipamentoDados> equipamentos = ponto.getEquipamentos().stream()
                .map(e -> new EquipamentoDados(e.getTipo(), e.getDescricao()))
                .toList();
        List<SoftwareDados> softwares = ponto.getSoftwares().stream()
                .map(s -> new SoftwareDados(s.getDados().getNome(), s.getDados().getUrlDownload(),
                        s.getDados().getTipoLicenca(), s.getDados().getObjetivo(), s.getEspeciesAtividades()))
                .toList();
        return new PontoResponse(ponto.getId(), ponto.getSigla(), ponto.getNome(), ponto.getTipo(),
                ponto.getDescricao(), capacidade, coordenadas, ponto.getDisponibilidade(),
                ponto.getMotivoInativacao(), ponto.getUnidadeConservacaoId(), siglaDaUc(ponto),
                equipamentos, softwares, ponto.getDataCadastro(), ponto.getStatus());
    }
}