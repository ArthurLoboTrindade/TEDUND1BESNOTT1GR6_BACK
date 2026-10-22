package br.ucsal.scmaf.solicitacao;

import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.torre;
import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.Equipamento;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.SoftwareMonitoramento;
import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoInstalacaoRepository;
import br.ucsal.scmaf.solicitacao.service.SolicitacaoInstalacaoService;

/** INST-002: o colaborador avalia e conclui a instalacao (RF42-RF45, RN14, RN17, RN20, RF28). */
@ExtendWith(MockitoExtension.class)
class SolicitacaoInstalacaoAvaliacaoTest {

    @Mock
    SolicitacaoInstalacaoRepository solicitacoes;

    @Mock
    PontoRepository pontos;

    @Mock
    UsuarioRepository usuarios;

    @Mock
    AuditoriaService auditoria;

    @Mock
    FiscalRepository fiscais;

    SolicitacaoInstalacaoService service;

    @BeforeEach
    void preparar() {
        service = new SolicitacaoInstalacaoService(solicitacoes, pontos, usuarios, auditoria, fiscais);
    }

    private static UnidadeConservacao uc(long id) {
        UnidadeConservacao uc = mock(UnidadeConservacao.class);
        lenient().when(uc.getId()).thenReturn(id);
        return uc;
    }

    /** O colaborador logado (id 9) e fiscal da UC informada. */
    private void fiscalDaUc(long ucId) {
        Fiscal fiscal = mock(Fiscal.class);
        lenient().when(fiscal.getUnidadeConservacaoId()).thenReturn(ucId);
        lenient().when(fiscais.findByUsuarioId(9L)).thenReturn(Optional.of(fiscal));
        lenient().when(usuarios.getReferenceById(9L)).thenReturn(usuario(9L));
    }

    /** Pedido (id 5) de um sensor e do software ClimaLog, num ponto da UC informada. */
    private static SolicitacaoInstalacao pedidoNaUc(long ucId) {
        PontoMonitoramento ponto = torre(1L, "T-01");
        ponto.vincularUnidade(uc(ucId));
        DadosSoftware clima = new DadosSoftware("ClimaLog", "https://exemplo.org/clima", TipoLicenca.SOFTWARE_LIVRE, "Clima");
        SolicitacaoInstalacao pedido = new SolicitacaoInstalacao(ponto, usuario(1L), Set.of(TipoEquipamento.SENSOR), List.of(clima));
        ReflectionTestUtils.setField(pedido, "id", 5L);
        return pedido;
    }

    @Test
    void pendentesSoDosPontosDaUcDoFiscal() { // RF42, RN17
        fiscalDaUc(5L);
        List<SolicitacaoInstalacao> daUc = List.of(pedidoNaUc(5L));
        when(solicitacoes.buscarPorStatusDaUc(StatusSolicitacao.PENDENTE, 5L)).thenReturn(daUc);

        assertThat(service.listarPendentes(9L)).hasSize(1);
    }

    @Test
    void colaboradorSemFiscalNaoVeAFila() { // RN17
        when(fiscais.findByUsuarioId(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listarAprovadas(9L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN17");
    }

    @Test
    void aprovarPendenteDaUcDoFiscal() { // RF43
        fiscalDaUc(5L);
        SolicitacaoInstalacao pedido = pedidoNaUc(5L);
        when(solicitacoes.findById(5L)).thenReturn(Optional.of(pedido));

        service.aprovar(5L, 9L);

        assertThat(pedido.getStatus()).isEqualTo(StatusSolicitacao.APROVADA);
        assertThat(pedido.getAvaliador().getId()).isEqualTo(9L);
        verify(auditoria).registrar(eq(AcaoAuditoria.APROVACAO), eq(pedido), any(), eq(9L));
    }

    @Test
    void aprovarDeOutraUcResponde404() { // RN17
        fiscalDaUc(5L);
        SolicitacaoInstalacao pedido = pedidoNaUc(6L);
        when(solicitacoes.findById(5L)).thenReturn(Optional.of(pedido));

        assertThatThrownBy(() -> service.aprovar(5L, 9L)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(pedido.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void aprovarComPontoInativoRecusa() { // RN20
        fiscalDaUc(5L);
        SolicitacaoInstalacao pedido = pedidoNaUc(5L);
        pedido.getPonto().inativar("MANUTENCAO");
        when(solicitacoes.findById(5L)).thenReturn(Optional.of(pedido));

        assertThatThrownBy(() -> service.aprovar(5L, 9L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN20");
    }

    @Test
    void reprovarExigeJustificativa() { // RF45, RN14
        fiscalDaUc(5L);
        SolicitacaoInstalacao pedido = pedidoNaUc(5L);
        when(solicitacoes.findById(5L)).thenReturn(Optional.of(pedido));

        assertThatThrownBy(() -> service.reprovar(5L, "  ", 9L)).isInstanceOf(RegraNegocioException.class);
        assertThat(pedido.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);

        service.reprovar(5L, "Sem energia no ponto", 9L);

        assertThat(pedido.getStatus()).isEqualTo(StatusSolicitacao.REPROVADA);
        assertThat(pedido.getJustificativa()).isEqualTo("Sem energia no ponto");
        verify(auditoria).registrar(eq(AcaoAuditoria.REPROVACAO), eq(pedido), any(), eq(9L));
    }

    @Test
    void concluirIncorporaEquipamentosESoftwaresAoPonto() { // RF44
        fiscalDaUc(5L);
        SolicitacaoInstalacao pedido = pedidoNaUc(5L);
        pedido.aprovar(usuario(9L));
        PontoMonitoramento ponto = pedido.getPonto();
        when(solicitacoes.findById(5L)).thenReturn(Optional.of(pedido));

        service.concluir(5L, List.of(List.of(" Umidade ", "")), 9L);

        assertThat(pedido.getStatus()).isEqualTo(StatusSolicitacao.CONCLUIDA);
        assertThat(pedido.getDataInstalacao()).isNotNull();
        assertThat(ponto.getEquipamentos()).extracting(Equipamento::getTipo).contains(TipoEquipamento.SENSOR);
        SoftwareMonitoramento novo = ponto.getSoftwares().get(ponto.getSoftwares().size() - 1);
        assertThat(novo.getDados().getNome()).isEqualTo("ClimaLog");
        assertThat(novo.getEspeciesAtividades()).containsExactly("Umidade");
        verify(auditoria).registrar(eq(AcaoAuditoria.ALTERACAO), eq(pedido), any(), eq(9L));
    }

    @Test
    void concluirComEspeciesFaltandoAMaisOuVaziasRecusa() { // RF44
        fiscalDaUc(5L);
        SolicitacaoInstalacao pedido = pedidoNaUc(5L);
        pedido.aprovar(usuario(9L));
        int softwaresAntes = pedido.getPonto().getSoftwares().size();
        when(solicitacoes.findById(5L)).thenReturn(Optional.of(pedido));

        assertThatThrownBy(() -> service.concluir(5L, List.of(), 9L)).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> service.concluir(5L, List.of(List.of("  ")), 9L)).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> service.concluir(5L, List.of(List.of("A"), List.of("B")), 9L))
                .isInstanceOf(RegraNegocioException.class);

        assertThat(pedido.getStatus()).isEqualTo(StatusSolicitacao.APROVADA);
        assertThat(pedido.getPonto().getSoftwares()).hasSize(softwaresAntes);
        verify(auditoria, never()).registrar(any(), any(), any(), any());
    }

    @Test
    void concluirQueNaoEstaAprovadaRecusa() { // RF44
        fiscalDaUc(5L);
        SolicitacaoInstalacao pedido = pedidoNaUc(5L);
        when(solicitacoes.findById(5L)).thenReturn(Optional.of(pedido));

        assertThatThrownBy(() -> service.concluir(5L, List.of(List.of("Umidade")), 9L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("APROVADAS");
    }
}