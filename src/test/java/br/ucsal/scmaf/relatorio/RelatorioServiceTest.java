package br.ucsal.scmaf.relatorio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.repository.AreaManejoRepository;
import br.ucsal.scmaf.cadastro.repository.OrgaoGestorRepository;
import br.ucsal.scmaf.cadastro.repository.UnidadeConservacaoRepository;
import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.relatorio.service.RelatorioService;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.ponto.domain.Capacidade;
import br.ucsal.scmaf.ponto.domain.Coordenadas;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.Equipamento;
import br.ucsal.scmaf.ponto.domain.MotivoInativacaoPonto;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.SoftwareMonitoramento;
import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.domain.UnidadeCapacidade;
import br.ucsal.scmaf.ponto.dto.PontoResponse;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RelatorioServiceTest {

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
        lenient().when(fiscais.findByUsuarioId(5L)).thenReturn(Optional.of(fiscalDaUc50()));
    }

    private static Fiscal fiscalDaUc50() {
        Responsavel pessoa = new Responsavel("Pessoa", null, null, null);
        UnidadeConservacao uc = new UnidadeConservacao("UC-50", "UC 50", null, pessoa,
                new OrgaoAmbientalGestor("OAG", "Orgao", null, pessoa));
        ReflectionTestUtils.setField(uc, "id", 50L);
        Usuario usuario = new Usuario("fiscal@scmaf.local", "$2a$10$x", "Fiscal",
                new Contato("fiscal@scmaf.local", null), Set.of(Perfil.COLABORADOR));
        return new Fiscal(usuario, "F-0005", uc);
    }

    /** Torre: exige equipamento e software (RN16). */
    private static PontoMonitoramento torre(String sigla) {
        return new PontoMonitoramento(sigla, "Torre " + sigla, TipoPonto.TORRE_OBSERVACAO, null,
                new Capacidade(5.0, UnidadeCapacidade.PESSOAS), new Coordenadas(-12.9, -38.5),
                List.of(new Equipamento(TipoEquipamento.CAMERA, "Camera de trilha")),
                List.of(new SoftwareMonitoramento(
                        new DadosSoftware("Monitor", "https://exemplo.org/monitor", TipoLicenca.SOFTWARE_LIVRE, "Contagem"),
                        List.of("Mico-leao-dourado"))));
    }

    @Test
    void trazPontosAtivosEInativos() {
        PontoMonitoramento ativo = torre("T-01");
        PontoMonitoramento inativo = torre("T-02");
        inativo.inativar("MANUTENCAO");
        when(pontos.daUnidadeConservacao(50L)).thenReturn(List.of(ativo, inativo));

        List<PontoResponse> relatorio = service.pontosDoColaborador(5L, "Colaborador").pontos();

        assertThat(relatorio).extracting(PontoResponse::sigla).containsExactly("T-01", "T-02");
        assertThat(relatorio.get(0).status()).isEqualTo(StatusCadastro.ATIVO);
        assertThat(relatorio.get(1).status()).isEqualTo(StatusCadastro.INATIVO);
        assertThat(relatorio.get(1).motivoInativacao()).isEqualTo(MotivoInativacaoPonto.MANUTENCAO);
    }

    @Test
    void copiaTodasAsInformacoesDoPonto() {
        when(pontos.daUnidadeConservacao(50L)).thenReturn(List.of(torre("T-01")));

        PontoResponse linha = service.pontosDoColaborador(5L, "Colaborador").pontos().get(0);

        assertThat(linha.nome()).isEqualTo("Torre T-01");
        assertThat(linha.tipo()).isEqualTo(TipoPonto.TORRE_OBSERVACAO);
        assertThat(linha.coordenadas().latitude()).isEqualTo(-12.9);
        assertThat(linha.capacidade().unidade()).isEqualTo(UnidadeCapacidade.PESSOAS);
        assertThat(linha.equipamentos()).hasSize(1);
        assertThat(linha.equipamentos().get(0).tipo()).isEqualTo(TipoEquipamento.CAMERA);
        assertThat(linha.softwares()).hasSize(1);
        assertThat(linha.softwares().get(0).especiesAtividades()).containsExactly("Mico-leao-dourado");
    }

    @Test
    void semPontosDevolveListaVazia() {
        when(pontos.daUnidadeConservacao(50L)).thenReturn(List.of());

        assertThat(service.pontosDoColaborador(5L, "Colaborador").pontos()).isEmpty();
    }

    @Test
    void colaboradorSemFiscalNaoTemRelatorioDePontos() { // RN17; o usuario 7 nao e fiscal
        assertThatThrownBy(() -> service.pontosDoColaborador(7L, "Colaborador")).isInstanceOf(RegraNegocioException.class);
    }
}