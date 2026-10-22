package br.ucsal.scmaf.relatorio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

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
import br.ucsal.scmaf.relatorio.dto.RelatorioSolicitacoesResponse;
import br.ucsal.scmaf.relatorio.dto.SolicitacaoRelatorioLinha;
import br.ucsal.scmaf.relatorio.service.RelatorioService;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoRepository;

/** REL-004 (RF46): solicitacoes avaliadas pelo colaborador. */
@ExtendWith(MockitoExtension.class)
class RelatorioColaboradorTest {

    private static final LocalDate AMANHA = LocalDate.now().plusDays(1);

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

    private static PontoMonitoramento trilha(String sigla) {
        return new PontoMonitoramento(sigla, "Trilha " + sigla, TipoPonto.TRILHA_PESQUISA, null,
                new Capacidade(10.0, UnidadeCapacidade.PESSOAS), new Coordenadas(-12.9, -38.5), List.of(), List.of());
    }

    private static Usuario pessoa(String nome) {
        return new Usuario(nome.toLowerCase() + "@scmaf.local", "$2a$10$x", nome,
                new Contato(nome.toLowerCase() + "@scmaf.local", null), Set.of(Perfil.USUARIO));
    }

    private static final Set<StatusSolicitacao> AVALIADAS =
            Set.of(StatusSolicitacao.APROVADA, StatusSolicitacao.REPROVADA, StatusSolicitacao.CONCLUIDA);

    @Test
    void usoAprovadoReprovadoEConcluidoComResultado() {
        PontoMonitoramento ponto = trilha("T-01");
        Usuario colaborador = pessoa("Colaborador");
        SolicitacaoUso aprovada = new SolicitacaoUso(ponto, pessoa("Ana"), AMANHA, LocalTime.of(7, 0), LocalTime.of(9, 0));
        aprovada.aprovar(colaborador);
        SolicitacaoUso reprovada = new SolicitacaoUso(ponto, pessoa("Bia"), AMANHA, LocalTime.of(10, 0), LocalTime.of(11, 0));
        reprovada.reprovar(colaborador, "Area em manutencao");
        SolicitacaoUso concluida = new SolicitacaoUso(ponto, pessoa("Caio"), AMANHA, LocalTime.of(13, 0), LocalTime.of(14, 0));
        concluida.aprovar(colaborador);
        ponto.reservar();
        concluida.confirmarLiberacao();
        when(solicitacoes.avaliadasPor(5L, AVALIADAS)).thenReturn(List.of(aprovada, reprovada, concluida));

        RelatorioSolicitacoesResponse relatorio = service.solicitacoesAvaliadasPor(5L, "Colaborador");
        List<SolicitacaoRelatorioLinha> linhas = relatorio.solicitacoes();

        assertThat(relatorio.emitidoPor()).isEqualTo("Colaborador");
        assertThat(relatorio.emitidoEm()).isNotNull();
        assertThat(linhas).extracting(SolicitacaoRelatorioLinha::resultado)
                .containsExactly("APROVADA", "REPROVADA", "APROVADA");
        assertThat(linhas.get(1).justificativa()).isEqualTo("Area em manutencao");
        assertThat(linhas.get(0).tipo()).isEqualTo("USO");
        assertThat(linhas.get(0).solicitanteNome()).isEqualTo("Ana");
        assertThat(linhas.get(0).horaInicio()).isEqualTo(LocalTime.of(7, 0));
        assertThat(linhas.get(2).status()).isEqualTo(StatusSolicitacao.CONCLUIDA);
        verify(solicitacoes).avaliadasPor(5L, AVALIADAS);
    }

    @Test
    void instalacaoTrazEquipamentosESoftwares() {
        SolicitacaoInstalacao inst = new SolicitacaoInstalacao(trilha("T-02"), pessoa("Ana"),
                Set.of(TipoEquipamento.SENSOR, TipoEquipamento.CAMERA),
                List.of(new DadosSoftware("Monitor", "https://exemplo.org/m", TipoLicenca.SOFTWARE_LIVRE, null)));
        inst.reprovar(pessoa("Colaborador"), "Sem energia no ponto");
        when(solicitacoes.avaliadasPor(5L, AVALIADAS)).thenReturn(List.of(inst));

        SolicitacaoRelatorioLinha linha = service.solicitacoesAvaliadasPor(5L, "Colaborador").solicitacoes().get(0);

        assertThat(linha.tipo()).isEqualTo("INSTALACAO");
        assertThat(linha.equipamentos()).containsExactly("CAMERA", "SENSOR");
        assertThat(linha.softwares()).containsExactly("Monitor");
        assertThat(linha.dataUso()).isNull();
        assertThat(linha.resultado()).isEqualTo("REPROVADA");
    }
}