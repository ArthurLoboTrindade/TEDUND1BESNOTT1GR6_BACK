package br.ucsal.scmaf.solicitacao;

import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.torre;
import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.StatusDisponibilidade;
import br.ucsal.scmaf.solicitacao.service.ValidadorSobreposicao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import org.springframework.test.util.ReflectionTestUtils;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoUsoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoUsoResponseDTO;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoUsoRepository;
import br.ucsal.scmaf.solicitacao.service.SolicitacaoUsoService;

@ExtendWith(MockitoExtension.class)
class SolicitacaoUsoServiceTest {

    private static final LocalDate AMANHA = LocalDate.now().plusDays(1);

    @Mock
    SolicitacaoUsoRepository solicitacoes;

    @Mock
    PontoRepository pontos;

    @Mock
    UsuarioRepository usuarios;

    @Mock
    EntityManager entityManager;

    @Mock
    AuditoriaService auditoria;

    @Mock
    FiscalRepository fiscais;

    SolicitacaoUsoService service;

    private static final UnidadeConservacao UC_A = uc(50L, "UC-A");
    private static final UnidadeConservacao UC_B = uc(60L, "UC-B");

    @BeforeEach
    void preparar() {
        service = new SolicitacaoUsoService(solicitacoes, pontos, usuarios, new ValidadorSobreposicao(), entityManager,
                auditoria, fiscais);
        // lenient: nem todo teste avalia, entao nem todo teste consulta o fiscal
        lenient().when(fiscais.findByUsuarioId(5L)).thenReturn(Optional.of(fiscal(5L, UC_A)));
    }

    private static UnidadeConservacao uc(Long id, String sigla) {
        Responsavel pessoa = new Responsavel("Pessoa", null, null, null);
        UnidadeConservacao uc = new UnidadeConservacao(sigla, "UC " + sigla, null, pessoa,
                new OrgaoAmbientalGestor("OAG", "Orgao", null, pessoa));
        ReflectionTestUtils.setField(uc, "id", id);
        return uc;
    }

    private static Fiscal fiscal(Long usuarioId, UnidadeConservacao uc) {
        return new Fiscal(usuario(usuarioId), "F-" + usuarioId, uc);
    }

    private static SolicitacaoUsoRequestDTO pedido(Long pontoId) {
        return new SolicitacaoUsoRequestDTO(pontoId, AMANHA, LocalTime.of(7, 0), LocalTime.of(9, 0));
    }

    /** Solicitacao pendente do usuario 1. */
    private static SolicitacaoUso doUsuario1() {
        PontoMonitoramento ponto = torre(1L, "T-01");
        ponto.vincularUnidade(UC_A);
        return new SolicitacaoUso(ponto, usuario(1L), AMANHA, LocalTime.of(7, 0), LocalTime.of(9, 0));
    }

    @Test
    void criarComPontoInexistenteResponde404() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario(1L)));
        when(pontos.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(pedido(99L), 1L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void cancelarDeOutroUsuarioResponde404() {
        SolicitacaoUso s = doUsuario1();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.cancelar(10L, 2L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void editarDeOutroUsuarioResponde404() {
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(doUsuario1()));

        assertThatThrownBy(() -> service.editar(10L, pedido(1L), 2L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void editarDoProprioUsuarioDevolveDadosNovos() {
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(doUsuario1()));
        when(pontos.findById(2L)).thenReturn(Optional.of(torre(2L, "T-02")));
        SolicitacaoUsoRequestDTO dto = new SolicitacaoUsoRequestDTO(2L, AMANHA, LocalTime.of(13, 0), LocalTime.of(14, 0));

        SolicitacaoUsoResponseDTO resposta = service.editar(10L, dto, 1L);

        assertThat(resposta.pontoSigla()).isEqualTo("T-02");
        assertThat(resposta.horaInicio()).isEqualTo(LocalTime.of(13, 0));
    }

    @Test
    void listarBuscaPeloUsuarioLogado() {
        when(solicitacoes.findBySolicitanteId(1L)).thenReturn(List.of(doUsuario1()));

        List<SolicitacaoUsoResponseDTO> lista = service.listarDoUsuario(1L);

        verify(solicitacoes).findBySolicitanteId(1L);
        assertThat(lista).hasSize(1);
    }

    @Test
    void criarGravaAuditoria() { // RF28
        PontoMonitoramento ponto = torre(1L, "T-01");
        ponto.vincularUnidade(UC_A);
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario(1L)));
        when(pontos.findById(1L)).thenReturn(Optional.of(ponto));
        when(solicitacoes.save(any(SolicitacaoUso.class))).thenAnswer(chamada -> chamada.getArgument(0));

        service.criar(pedido(1L), 1L);

        verify(auditoria).registrar(eq(AcaoAuditoria.CRIACAO), any(SolicitacaoUso.class), any(), eq(1L));
    }

    @Test
    void editarGravaAuditoria() { // RF28
        SolicitacaoUso s = doUsuario1();
        PontoMonitoramento ponto = s.getPonto();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));
        when(pontos.findById(1L)).thenReturn(Optional.of(ponto));

        service.editar(10L, new SolicitacaoUsoRequestDTO(1L, AMANHA, LocalTime.of(13, 0), LocalTime.of(14, 0)), 1L);

        verify(auditoria).registrar(eq(AcaoAuditoria.ALTERACAO), eq(s), any(), eq(1L));
    }

    @Test
    void cancelarGravaAuditoria() { // RF28
        SolicitacaoUso s = doUsuario1();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        service.cancelar(10L, 1L);

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.CANCELADA);
        verify(auditoria).registrar(eq(AcaoAuditoria.CANCELAMENTO), eq(s), any(), eq(1L));
    }

    // ---------- SOLIC-004 ----------

    @Test
    void listarPendentesBuscaSoPendentes() { // RF39
        when(solicitacoes.findByStatusAndPontoUnidadeConservacaoIdOrderByDataSolicitacaoAsc(StatusSolicitacao.PENDENTE, 50L))
                .thenReturn(List.of(doUsuario1()));

        assertThat(service.listarPendentes(5L)).hasSize(1);
    }

    @Test
    void aprovarComPontoIndisponivelERecusado() { // RN11
        SolicitacaoUso s = doUsuario1();
        s.getPonto().reservar();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.aprovar(10L, 5L)).isInstanceOf(RegraNegocioException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void aprovarComPontoInativoERecusado() { // RN11
        SolicitacaoUso s = doUsuario1();
        s.getPonto().inativar("MANUTENCAO");
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.aprovar(10L, 5L)).isInstanceOf(RegraNegocioException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void aprovarComConflitoDeHorarioERecusado() { // RN12
        SolicitacaoUso s = doUsuario1(); // amanha 07:00-09:00
        SolicitacaoUso aprovada = new SolicitacaoUso(s.getPonto(), usuario(2L), AMANHA,
                LocalTime.of(8, 0), LocalTime.of(10, 0));
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));
        when(solicitacoes.findConflitos(1L, AMANHA, StatusSolicitacao.APROVADA)).thenReturn(List.of(aprovada));

        assertThatThrownBy(() -> service.aprovar(10L, 5L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Conflito");
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
        assertThat(s.getPonto().getDisponibilidade()).isEqualTo(StatusDisponibilidade.DISPONIVEL);
    }

    @Test
    void aprovarReservaOPontoTravaEGravaAvaliador() { // RN13, RNF18, RF28
        SolicitacaoUso s = doUsuario1();
        PontoMonitoramento ponto = s.getPonto();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));
        when(solicitacoes.findConflitos(1L, AMANHA, StatusSolicitacao.APROVADA)).thenReturn(List.of());
        when(usuarios.getReferenceById(5L)).thenReturn(usuario(5L));

        service.aprovar(10L, 5L);

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.APROVADA);
        assertThat(s.getAvaliador().getId()).isEqualTo(5L);
        assertThat(s.getDataAvaliacao()).isNotNull();
        assertThat(ponto.getDisponibilidade()).isEqualTo(StatusDisponibilidade.INDISPONIVEL);
        verify(entityManager).refresh(ponto, LockModeType.PESSIMISTIC_WRITE);
        verify(auditoria).registrar(eq(AcaoAuditoria.APROVACAO), eq(s), any(), eq(5L));
    }

    @Test
    void aprovarQueNaoEstaPendenteERecusado() {
        SolicitacaoUso s = doUsuario1();
        s.cancelar();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.aprovar(10L, 5L)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void aprovarInexistenteResponde404() {
        when(solicitacoes.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.aprovar(99L, 5L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void reprovarSemJustificativaERecusado() { // RN14
        SolicitacaoUso s = doUsuario1();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.reprovar(10L, null, 5L)).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> service.reprovar(10L, "   ", 5L)).isInstanceOf(RegraNegocioException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void reprovarComJustificativaGravaOsDados() { // RF41, RF28
        SolicitacaoUso s = doUsuario1();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));
        when(usuarios.getReferenceById(5L)).thenReturn(usuario(5L));

        service.reprovar(10L, "  Area em manutencao  ", 5L);

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.REPROVADA);
        assertThat(s.getJustificativa()).isEqualTo("Area em manutencao");
        assertThat(s.getAvaliador().getId()).isEqualTo(5L);
        assertThat(s.getDataAvaliacao()).isNotNull();
        verify(auditoria).registrar(eq(AcaoAuditoria.REPROVACAO), eq(s), any(), eq(5L));
    }

    @Test
    void reprovarQueNaoEstaPendenteERecusado() {
        SolicitacaoUso s = doUsuario1();
        s.cancelar();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.reprovar(10L, "motivo", 5L)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void confirmarLiberacaoDevolveOPonto() { // RF51, RN13, RF28
        SolicitacaoUso s = doUsuario1();
        s.aprovar(usuario(5L));
        s.getPonto().reservar();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        service.confirmarLiberacao(10L, 1L);

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.CONCLUIDA);
        assertThat(s.getDataLiberacao()).isNotNull();
        assertThat(s.getPonto().getDisponibilidade()).isEqualTo(StatusDisponibilidade.DISPONIVEL);
        verify(auditoria).registrar(eq(AcaoAuditoria.LIBERACAO), eq(s), any(), eq(1L));
    }

    @Test
    void confirmarLiberacaoDePendenteERecusado() {
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(doUsuario1()));

        assertThatThrownBy(() -> service.confirmarLiberacao(10L, 1L)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void confirmarLiberacaoDeOutroUsuarioResponde404() { // RN18
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(doUsuario1()));

        assertThatThrownBy(() -> service.confirmarLiberacao(10L, 2L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void aprovarSolicitacaoDeOutraUcResponde404() {
        SolicitacaoUso s = doUsuario1(); // ponto da UC-A
        when(fiscais.findByUsuarioId(6L)).thenReturn(Optional.of(fiscal(6L, UC_B)));
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.aprovar(10L, 6L)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
        assertThat(s.getPonto().getDisponibilidade()).isEqualTo(StatusDisponibilidade.DISPONIVEL);
    }

    @Test
    void reprovarSolicitacaoDeOutraUcResponde404() {
        SolicitacaoUso s = doUsuario1();
        when(fiscais.findByUsuarioId(6L)).thenReturn(Optional.of(fiscal(6L, UC_B)));
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.reprovar(10L, "motivo", 6L)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void colaboradorSemFiscalNaoAvaliaNemVeAFila() { // usuario 7 nao e fiscal
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(doUsuario1()));

        assertThatThrownBy(() -> service.aprovar(10L, 7L)).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> service.reprovar(10L, "motivo", 7L)).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> service.listarPendentes(7L)).isInstanceOf(RegraNegocioException.class);
    }
}
