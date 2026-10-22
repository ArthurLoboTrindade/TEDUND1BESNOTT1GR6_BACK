package br.ucsal.scmaf.relatorio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import br.ucsal.scmaf.solicitacao.repository.SolicitacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.domain.MotivoInativacaoFiscal;
import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.cadastro.domain.AreaManejo;
import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.domain.TipoManejo;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.repository.AreaManejoRepository;
import br.ucsal.scmaf.cadastro.repository.OrgaoGestorRepository;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.relatorio.dto.RelatorioFiscaisResponse;
import br.ucsal.scmaf.relatorio.dto.RelatorioHierarquicoResponse;
import br.ucsal.scmaf.relatorio.service.RelatorioService;

/** REL-002 (RF30) e REL-003 (RF31), com a RN24. */
@ExtendWith(MockitoExtension.class)
class RelatorioAdministradorTest {

    private static final Sort POR_SIGLA = Sort.by("sigla");

    @Mock PontoRepository pontos;
    @Mock OrgaoGestorRepository orgaos;
    @Mock UnidadeConservacaoRepository unidades;
    @Mock AreaManejoRepository areas;
    @Mock FiscalRepository fiscais;
    @Mock SolicitacaoRepository solicitacoes;

    RelatorioService service;

    @BeforeEach
    void preparar() {
        service = new RelatorioService(pontos, orgaos, unidades, areas, fiscais, solicitacoes);
    }

    // ---------- fabricas (o id vem da EntidadeBase, sem setter) ----------

    private static <T> T comId(T entidade, Long id) {
        ReflectionTestUtils.setField(entidade, "id", id);
        return entidade;
    }

    private static Responsavel pessoa(String nome) {
        return new Responsavel(nome, null, null, null);
    }

    private static OrgaoAmbientalGestor oag(Long id, String sigla) {
        return comId(new OrgaoAmbientalGestor(sigla, "Orgao " + sigla, null, pessoa("Diretor")), id);
    }

    private static UnidadeConservacao uc(Long id, String sigla, OrgaoAmbientalGestor oag) {
        return comId(new UnidadeConservacao(sigla, "UC " + sigla, null, pessoa("Gestor"), oag), id);
    }

    private static TipoManejo tipo(Long id, String nome) {
        return comId(new TipoManejo(nome, null), id);
    }

    private static AreaManejo area(Long id, String sigla, UnidadeConservacao uc, TipoManejo... tipos) {
        return comId(new AreaManejo(sigla, "Area " + sigla, pessoa("Ana"), uc, Set.of(tipos)), id);
    }

    private static Fiscal fiscal(Long id, String nome, String matricula, UnidadeConservacao uc) {
        Usuario usuario = comId(new Usuario(nome.toLowerCase() + "@scmaf.local", "$2a$10$x", nome,
                new Contato(nome.toLowerCase() + "@scmaf.local", null), Set.of(Perfil.COLABORADOR)), id);
        return comId(new Fiscal(usuario, matricula, uc), id);
    }

    @Test
    void hierarquiaAgrupaOrgaoUcEArea() {
        OrgaoAmbientalGestor inema = oag(1L, "INEMA");
        OrgaoAmbientalGestor sema = oag(2L, "SEMA");             // sem UC
        UnidadeConservacao parna = uc(10L, "PARNA", inema);
        UnidadeConservacao rebio = uc(11L, "REBIO", inema);      // sem area
        AreaManejo am = area(100L, "AM-01", parna, tipo(1L, "Visitacao"), tipo(2L, "Pesquisa"));
        when(orgaos.findAll(POR_SIGLA)).thenReturn(List.of(inema, sema));
        when(unidades.findAll(POR_SIGLA)).thenReturn(List.of(parna, rebio));
        when(areas.findAllByOrderBySiglaAsc()).thenReturn(List.of(am));

        RelatorioHierarquicoResponse r = service.hierarquia("Administrador");

        assertThat(r.orgaos()).extracting(RelatorioHierarquicoResponse.Orgao::sigla).containsExactly("INEMA", "SEMA");
        assertThat(r.orgaos().get(0).unidades()).extracting(RelatorioHierarquicoResponse.Unidade::sigla)
                .containsExactly("PARNA", "REBIO");
        RelatorioHierarquicoResponse.Area a = r.orgaos().get(0).unidades().get(0).areas().get(0);
        assertThat(a.sigla()).isEqualTo("AM-01");
        assertThat(a.responsavelTecnico()).isEqualTo("Ana");
        assertThat(a.tiposManejo()).containsExactly("Pesquisa", "Visitacao");
        assertThat(r.orgaos().get(0).unidades().get(1).areas()).isEmpty();   // UC sem area
        assertThat(r.orgaos().get(1).unidades()).isEmpty();                   // OAG sem UC
    }

    @Test
    void hierarquiaTrazInativosComOStatus() {
        OrgaoAmbientalGestor inema = oag(1L, "INEMA");
        UnidadeConservacao parna = uc(10L, "PARNA", inema);
        AreaManejo am = area(100L, "AM-01", parna, tipo(1L, "Pesquisa"));
        am.inativar(null);
        when(orgaos.findAll(POR_SIGLA)).thenReturn(List.of(inema));
        when(unidades.findAll(POR_SIGLA)).thenReturn(List.of(parna));
        when(areas.findAllByOrderBySiglaAsc()).thenReturn(List.of(am));

        RelatorioHierarquicoResponse r = service.hierarquia("Administrador");

        assertThat(r.orgaos().get(0).unidades().get(0).areas().get(0).status()).isEqualTo(StatusCadastro.INATIVO);
    }

    @Test
    void hierarquiaIdentificaEmissorEDataHora() { // RN24
        when(orgaos.findAll(POR_SIGLA)).thenReturn(List.of());
        when(unidades.findAll(POR_SIGLA)).thenReturn(List.of());
        when(areas.findAllByOrderBySiglaAsc()).thenReturn(List.of());

        RelatorioHierarquicoResponse r = service.hierarquia("Administrador");

        assertThat(r.emitidoPor()).isEqualTo("Administrador");
        assertThat(r.emitidoEm()).isNotNull();
        assertThat(r.orgaos()).isEmpty();
    }

    @Test
    void fiscaisPorUcENomeComInativoEEmissor() {
        OrgaoAmbientalGestor inema = oag(1L, "INEMA");
        UnidadeConservacao rebio = uc(11L, "REBIO", inema);
        UnidadeConservacao parna = uc(10L, "PARNA", inema);
        Fiscal bruno = fiscal(1L, "Bruno", "F-0001", rebio);
        Fiscal carla = fiscal(2L, "Carla", "F-0002", parna);
        Fiscal ana = fiscal(3L, "Ana", "F-0003", parna);
        ana.inativar(MotivoInativacaoFiscal.AFASTAMENTO, "Licenca", 99L);
        when(fiscais.findAllByOrderByMatriculaAsc()).thenReturn(List.of(bruno, carla, ana));

        RelatorioFiscaisResponse r = service.fiscais("Administrador");

        assertThat(r.fiscais()).extracting(RelatorioFiscaisResponse.Linha::nome).containsExactly("Ana", "Carla", "Bruno");
        assertThat(r.fiscais().get(0).status()).isEqualTo(StatusCadastro.INATIVO);
        assertThat(r.fiscais().get(0).ucSigla()).isEqualTo("PARNA");
        assertThat(r.fiscais().get(0).matricula()).isEqualTo("F-0003");
        assertThat(r.emitidoPor()).isEqualTo("Administrador");
        assertThat(r.emitidoEm()).isNotNull();
    }
}