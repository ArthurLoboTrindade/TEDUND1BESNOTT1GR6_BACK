package br.ucsal.scmaf.relatorio.service;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.cadastro.domain.AreaManejo;
import br.ucsal.scmaf.cadastro.domain.TipoManejo;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.repository.AreaManejoRepository;
import br.ucsal.scmaf.cadastro.repository.OrgaoGestorRepository;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.ponto.dto.PontoResponse;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.relatorio.dto.RelatorioFiscaisResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioHierarquicoResponse;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private static final Sort POR_SIGLA = Sort.by("sigla");

    private final PontoRepository pontos;
    private final OrgaoGestorRepository orgaos;
    private final UnidadeConservacaoRepository unidades;
    private final AreaManejoRepository areas;
    private final FiscalRepository fiscais;

    public RelatorioService(PontoRepository pontos, OrgaoGestorRepository orgaos,
                            UnidadeConservacaoRepository unidades, AreaManejoRepository areas, FiscalRepository fiscais) {
        this.pontos = pontos;
        this.orgaos = orgaos;
        this.unidades = unidades;
        this.areas = areas;
        this.fiscais = fiscais;
    }

    /**
     * RF46 (parte dos pontos): todos os pontos cadastrados, ativos e inativos, por sigla.
     * PENDENTE RN17: so os pontos da UC do colaborador, quando o ponto tiver UC (BACK #46).
     */
    public List<PontoResponse> pontosDoColaborador() {
        return pontos.findAll(POR_SIGLA).stream()
                .map(PontoResponse::de)
                .toList();
    }
    /**
     * RF30 + RN24: OAG -> UC -> Areas, ativos e inativos, tudo por sigla.
     */
    public RelatorioHierarquicoResponse hierarquia(String emissor) {
        Map<Long, List<AreaManejo>> areasPorUc = areas.findAllByOrderBySiglaAsc().stream()
                .collect(Collectors.groupingBy(area -> area.getUnidadeConservacao().getId()));
        Map<Long, List<UnidadeConservacao>> ucsPorOrgao = unidades.findAll(POR_SIGLA).stream()
                .collect(Collectors.groupingBy(uc -> uc.getOrgaoGestor().getId()));

        List<RelatorioHierarquicoResponse.Orgao> lista = orgaos.findAll(POR_SIGLA).stream()
                .map(oag -> new RelatorioHierarquicoResponse.Orgao(oag.getSigla(), oag.getNome(), oag.getStatus(),
                        ucsPorOrgao.getOrDefault(oag.getId(), List.of()).stream()
                                .map(uc -> unidade(uc, areasPorUc))
                                .toList()))
                .toList();
        return new RelatorioHierarquicoResponse(emissor, LocalDateTime.now(), lista);
    }

    /** RF31 + RN24: fiscais por sigla da UC e depois por nome, ativos e inativos. */
    public RelatorioFiscaisResponse fiscais(String emissor) {
        List<RelatorioFiscaisResponse.Linha> linhas = fiscais.findAllByOrderByMatriculaAsc().stream()
                .sorted(Comparator
                        .comparing((Fiscal f) -> f.getUnidadeConservacao().getSigla(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(f -> f.getUsuario().getNome(), String.CASE_INSENSITIVE_ORDER))
                .map(f -> new RelatorioFiscaisResponse.Linha(
                        f.getUsuario().getNome(), f.getMatricula(), f.getStatus(),
                        f.getUnidadeConservacao().getSigla(), f.getUnidadeConservacao().getNome()))
                .toList();
        return new RelatorioFiscaisResponse(emissor, LocalDateTime.now(), linhas);
    }

    private static RelatorioHierarquicoResponse.Unidade unidade(UnidadeConservacao uc, Map<Long, List<AreaManejo>> areasPorUc) {
        return new RelatorioHierarquicoResponse.Unidade(uc.getSigla(), uc.getNome(), uc.getStatus(),
                areasPorUc.getOrDefault(uc.getId(), List.of()).stream()
                        .map(RelatorioService::area)
                        .toList());
    }

    private static RelatorioHierarquicoResponse.Area area(AreaManejo area) {
        return new RelatorioHierarquicoResponse.Area(area.getSigla(), area.getDescricao(), area.getStatus(),
                area.getResponsavelTecnico() == null ? null : area.getResponsavelTecnico().getNome(),
                area.getTiposManejo().stream()
                        .map(TipoManejo::getNome)
                        .sorted(String.CASE_INSENSITIVE_ORDER)
                        .toList());
    }
}
