package br.ucsal.scmaf.relatorio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import br.ucsal.scmaf.relatorio.dto.RelatorioSolicitacoesResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.cadastro.repository.AreaManejoRepository;
import br.ucsal.scmaf.cadastro.repository.OrgaoGestorRepository;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.ponto.domain.Capacidade;
import br.ucsal.scmaf.ponto.domain.Coordenadas;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.domain.UnidadeCapacidade;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.relatorio.dto.SolicitacaoRelatorioLinha;
import br.ucsal.scmaf.relatorio.service.RelatorioService;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoRepository;

/**
 * REL-005 (RF55  RN18): solicitacoes do usuario logado.
 */
@ExtendWith(MockitoExtension.class)
class RelatorioUsuarioTest {

    private static final LocalDate AMANHA = LocalDate.now().plusDays(1);

    @Mock
    PontoRepository pontos;
    @Mock
    OrgaoGestorRepository orgaos;
    @Mock
    UnidadeConservacaoRepository unidades;
    @Mock
    AreaManejoRepository areas;
    @Mock
    FiscalRepository fiscais;
    @Mock
    SolicitacaoRepository solicitacoes;

    RelatorioService service;

    @BeforeEach
    void preparar() {
        service = new RelatorioService(pontos, orgaos, unidades, areas, fiscais, solicitacoes);
    }

    private static PontoMonitoramento trilha(String sigla) {
        return new PontoMonitoramento(sigla, "Trilha " + sigla, TipoPonto.TRILHA_PESQUISA, null,
                new Capacidade(10.0, UnidadeCapacidade.PESSOAS), new Coordenadas(-12.9, -38.5), List.of(), List.of());
    }

    private static Usuario pessoa(String nome) {
        return new Usuario(nome.toLowerCase()+"@scmaf.local", "$2a$10$x", nome,
                new Contato(nome.toLowerCase()+"@scmaf.local", null), Set.of(Perfil.USUARIO));
    }

    @Test
    void buscaSoAsDoSolicitanteEmTodosOsStatus() {
        PontoMonitoramento ponto = trilha("T-01");
        Usuario ana = pessoa("Ana");
        SolicitacaoUso pendente = new SolicitacaoUso(ponto, ana, AMANHA, LocalTime.of(7, 0), LocalTime.of(8, 0));
        SolicitacaoUso cancelada = new SolicitacaoUso(ponto, ana, AMANHA, LocalTime.of(9, 0), LocalTime.of(10, 0));
        cancelada.cancelar();
        SolicitacaoUso reprovada = new SolicitacaoUso(ponto, ana, AMANHA, LocalTime.of(11, 0), LocalTime.of(12, 0));
        reprovada.reprovar(pessoa("Colaborador"), "Area em manutencao");
        when(solicitacoes.doSolicitante(7L)).thenReturn(List.of(pendente, cancelada, reprovada));

        RelatorioSolicitacoesResponse relatorio = service.solicitacoesDoUsuario(7L, "Ana");
        List<SolicitacaoRelatorioLinha> linhas = relatorio.solicitacoes();

        assertThat(relatorio.emitidoPor()).isEqualTo("Ana");
        assertThat(relatorio.emitidoEm()).isNotNull();
        assertThat(linhas).extracting(SolicitacaoRelatorioLinha::status)
                .containsExactly(StatusSolicitacao.PENDENTE, StatusSolicitacao.CANCELADA, StatusSolicitacao.REPROVADA);
        assertThat(linhas).extracting(SolicitacaoRelatorioLinha::resultado)
                .containsExactly(null, null, "REPROVADA");
        assertThat(linhas.get(2).justificativa()).isEqualTo("Area em manutencao");
        assertThat(linhas.get(0).dataAvaliacao()).isNull();
        verify(solicitacoes).doSolicitante(7L);
    }

    @Test
    void trazUsoEInstalacaoComOResumo() {
        Usuario ana = pessoa("Ana");
        SolicitacaoUso uso = new SolicitacaoUso(trilha("T-01"), ana, AMANHA, LocalTime.of(7, 0), LocalTime.of(9, 0));
        SolicitacaoInstalacao inst = new SolicitacaoInstalacao(trilha("T-02"), ana,
                Set.of(TipoEquipamento.SENSOR, TipoEquipamento.CAMERA),
                List.of(new DadosSoftware("Monitor", "https://exemplo.org/m", TipoLicenca.SOFTWARE_LIVRE, null)));
        inst.aprovar(pessoa("Colaborador"));
        when(solicitacoes.doSolicitante(7L)).thenReturn(List.of(uso, inst));

        List<SolicitacaoRelatorioLinha> linhas = service.solicitacoesDoUsuario(7L, "Ana").solicitacoes();

        assertThat(linhas).extracting(SolicitacaoRelatorioLinha::tipo).containsExactly("USO", "INSTALACAO");
        assertThat(linhas.get(0).dataUso()).isEqualTo(AMANHA);
        assertThat(linhas.get(0).horaInicio()).isEqualTo(LocalTime.of(7, 0));
        assertThat(linhas.get(1).pontoSigla()).isEqualTo("T-02");
        assertThat(linhas.get(1).equipamentos()).containsExactly("CAMERA", "SENSOR");
        assertThat(linhas.get(1).softwares()).containsExactly("Monitor");
        assertThat(linhas.get(1).resultado()).isEqualTo("APROVADA");
    }
}