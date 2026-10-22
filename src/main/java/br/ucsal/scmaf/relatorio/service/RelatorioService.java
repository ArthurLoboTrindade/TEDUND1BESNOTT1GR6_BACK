package br.ucsal.scmaf.relatorio.service;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.cadastro.domain.AreaManejo;
import br.ucsal.scmaf.cadastro.domain.TipoManejo;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.repository.AreaManejoRepository;
import br.ucsal.scmaf.cadastro.repository.OrgaoGestorRepository;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.dto.PontoResponse;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.relatorio.dto.RelatorioFiscaisResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioHierarquicoResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioPontosResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioSolicitacoesResponse;
import br.ucsal.scmaf.relatorio.dto.SolicitacaoRelatorioLinha;
import br.ucsal.scmaf.solicitacao.domain.Solicitacao;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private final SolicitacaoRepository solicitacoes;


    public RelatorioService(PontoRepository pontos, OrgaoGestorRepository orgaos,
                            UnidadeConservacaoRepository unidades, AreaManejoRepository areas, FiscalRepository fiscais, SolicitacaoRepository solicitacoes) {
        this.pontos = pontos;
        this.orgaos = orgaos;
        this.unidades = unidades;
        this.areas = areas;
        this.fiscais = fiscais;
        this.solicitacoes = solicitacoes;
    }

    /**
     * RF46 + RN17 + RN24: os pontos da UC do fiscal logado, ativos e inativos, por sigla.
     */
    public RelatorioPontosResponse pontosDoColaborador(Long usuarioId, String emissor) {
        Long uc = fiscais.findByUsuarioId(usuarioId)
                .map(Fiscal::getUnidadeConservacaoId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Somente um fiscal vinculado a uma UC tem relatorio de pontos (RN17)."));
        List<PontoResponse> lista = pontos.daUnidadeConservacao(uc).stream()
                .map(PontoResponse::de)
                .toList();
        return new RelatorioPontosResponse(emissor, LocalDateTime.now(), lista);
    }

    /** RF46 + RN24: solicitacoes (uso e instalacao) que o colaborador logado aprovou ou reprovou. */
    public RelatorioSolicitacoesResponse solicitacoesAvaliadasPor(Long avaliadorId, String emissor) {
        List<SolicitacaoRelatorioLinha> linhas = solicitacoes.avaliadasPor(avaliadorId,
                        Set.of(StatusSolicitacao.APROVADA, StatusSolicitacao.REPROVADA, StatusSolicitacao.CONCLUIDA))
                .stream()
                .map(RelatorioService::linha)
                .toList();
        return new RelatorioSolicitacoesResponse(emissor, LocalDateTime.now(), linhas);
    }

    /** RF55 + RN18: solicitacoes (uso e instalacao) do usuario logado, em todos os status. */
    public RelatorioSolicitacoesResponse solicitacoesDoUsuario(Long usuarioId, String emissor) {
        List<SolicitacaoRelatorioLinha> linhas =solicitacoes.doSolicitante(usuarioId).stream().map(RelatorioService::linha).toList();
        return new RelatorioSolicitacoesResponse(emissor, LocalDateTime.now(), linhas);
    }

    static SolicitacaoRelatorioLinha linha(Solicitacao s) {
        String resultado = switch (s.getStatus()) {
            case APROVADA, CONCLUIDA -> "APROVADA";
            case REPROVADA -> "REPROVADA";
            default -> null;
        };
        if (s instanceof SolicitacaoUso uso) {
            return new SolicitacaoRelatorioLinha(uso.getId(), "USO", uso.getPonto().getSigla(),
                    uso.getSolicitante().getNome(), uso.getDataUso(), uso.getHoraInicio(), uso.getHoraFim(),
                    List.of(), List.of(), uso.getStatus(), resultado, uso.getJustificativa(),
                    uso.getDataSolicitacao(), uso.getDataAvaliacao());
        }
        SolicitacaoInstalacao inst = (SolicitacaoInstalacao) s;
        return new SolicitacaoRelatorioLinha(inst.getId(), "INSTALACAO", inst.getPonto().getSigla(),
                inst.getSolicitante().getNome(), null, null, null,
                inst.getEquipamentos().stream().map(Enum::name).sorted().toList(),
                inst.getSoftwares().stream().map(DadosSoftware::getNome).toList(),
                inst.getStatus(), resultado, inst.getJustificativa(),
                inst.getDataSolicitacao(), inst.getDataAvaliacao());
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
