package br.ucsal.scmaf.ponto.service;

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
import java.util.Map;
import java.util.Optional;

import br.ucsal.scmaf.solicitacao.repository.SolicitacaoInstalacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import br.ucsal.scmaf.acesso.domain.Fiscal;
import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.core.UsuarioLogado;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.Capacidade;
import br.ucsal.scmaf.ponto.domain.Coordenadas;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.domain.UnidadeCapacidade;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoUsoRepository;

@ExtendWith(MockitoExtension.class)
class PontoServiceTest {

    @Mock
    PontoRepository repository;

    @Mock
    FiscalRepository fiscais;

    @Mock
    UsuarioLogado usuarioLogado;

    @Mock
    AuditoriaService auditoriaService;

    @Mock
    SolicitacaoUsoRepository solicitacoes;

    @Mock
    SolicitacaoInstalacaoRepository instalacoes;

    PontoService service;

    @BeforeEach
    void criarService() {
        service = new PontoService(repository, fiscais, usuarioLogado, solicitacoes, instalacoes);
        service.setAuditoriaService(auditoriaService);
        service.setUsuarioLogado(usuarioLogado);
    }

    private static PontoMonitoramento trilha(String sigla, String nome) {
        return new PontoMonitoramento(sigla, nome, TipoPonto.TRILHA_PESQUISA, null,
                new Capacidade(10.0, UnidadeCapacidade.PESSOAS), new Coordenadas(-12.9, -38.5),
                List.of(), List.of());
    }

    private static PontoMonitoramento pontoDa(UnidadeConservacao uc, String sigla) {
        PontoMonitoramento ponto = trilha(sigla, "Ponto " + sigla);
        ponto.vincularUnidade(uc);
        return ponto;
    }

    private static UnidadeConservacao uc(long id, boolean ativa) {
        UnidadeConservacao uc = mock(UnidadeConservacao.class);
        lenient().when(uc.getId()).thenReturn(id);
        lenient().when(uc.estaAtiva()).thenReturn(ativa);
        return uc;
    }

    /** O usuario logado (id 9) e um fiscal da UC informada. */
    private void fiscalLogadoNa(UnidadeConservacao uc) {
        Fiscal fiscal = mock(Fiscal.class);
        lenient().when(fiscal.getUnidadeConservacao()).thenReturn(uc);
        Long ucId = uc.getId();
        lenient().when(fiscal.getUnidadeConservacaoId()).thenReturn(ucId);
        lenient().when(usuarioLogado.id()).thenReturn(Optional.of(9L));
        lenient().when(fiscais.findByUsuarioId(9L)).thenReturn(Optional.of(fiscal));
    }

    /** O usuario logado (id 9) e COLABORADOR, mas nao tem registro de fiscal (ex.: duplo@). */
    private void colaboradorSemFiscal() {
        when(usuarioLogado.id()).thenReturn(Optional.of(9L));
        when(fiscais.findByUsuarioId(9L)).thenReturn(Optional.empty());
    }

    @Test
    void criarVinculaAUcDoFiscalLogadoESalva() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        PontoMonitoramento novo = trilha("PT-01", "Trilha norte");
        when(repository.existsBySiglaIgnoreCase("PT-01")).thenReturn(false);
        when(repository.saveAndFlush(novo)).thenReturn(novo);

        assertThat(service.criar(novo)).isSameAs(novo);
        assertThat(novo.getUnidadeConservacao()).isSameAs(uc);
    }

    @Test
    void criarSemSerFiscalRecusa() {
        colaboradorSemFiscal();
        PontoMonitoramento novo = trilha("PT-01", "Trilha norte");
        when(repository.existsBySiglaIgnoreCase("PT-01")).thenReturn(false);

        assertThatThrownBy(() -> service.criar(novo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN17");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void criarComUcInativaRecusa() {
        fiscalLogadoNa(uc(5L, false));
        PontoMonitoramento novo = trilha("PT-01", "Trilha norte");
        when(repository.existsBySiglaIgnoreCase("PT-01")).thenReturn(false);

        assertThatThrownBy(() -> service.criar(novo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN20");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void criarComSiglaRepetidaRecusaENaoSalva() {
        PontoMonitoramento novo = trilha("PT-01", "Trilha norte");
        when(repository.existsBySiglaIgnoreCase("PT-01")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(novo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("PT-01");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void fiscalNaoEnxergaPontoDeOutraUc() {
        fiscalLogadoNa(uc(5L, true));
        PontoMonitoramento deOutraUc = pontoDa(uc(6L, true), "PT-09");
        when(repository.findById(7L)).thenReturn(Optional.of(deOutraUc));

        assertThatThrownBy(() -> service.buscarPorId(7L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void fiscalEnxergaPontoDaPropriaUc() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        PontoMonitoramento daUc = pontoDa(uc, "PT-01");
        when(repository.findById(7L)).thenReturn(Optional.of(daUc));

        assertThat(service.buscarPorId(7L)).isSameAs(daUc);
    }

    @Test
    void colaboradorSemFiscalNaoEditaNemExclui() {
        colaboradorSemFiscal();
        PontoMonitoramento ponto = pontoDa(uc(5L, true), "PT-01");
        when(repository.findById(7L)).thenReturn(Optional.of(ponto));

        assertThatThrownBy(() -> service.atualizar(7L, trilha("PT-01", "Outro nome")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN17");
        assertThatThrownBy(() -> service.excluir(7L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN17");
        verify(repository, never()).saveAndFlush(any());
        verify(repository, never()).delete(any(PontoMonitoramento.class));
    }

    @Test
    void reativarSemSerFiscalRecusa() {
        PontoMonitoramento ponto = pontoDa(uc(5L, true), "PT-01");
        ponto.inativar("OUTRO");
        colaboradorSemFiscal();
        when(repository.findById(7L)).thenReturn(Optional.of(ponto));

        assertThatThrownBy(() -> service.reativar(7L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN17");
        assertThat(ponto.getStatus()).isEqualTo(StatusCadastro.INATIVO);
    }

    @Test
    void excluirPontoComSolicitacoesRecusa() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        when(repository.findById(7L)).thenReturn(Optional.of(pontoDa(uc, "PT-01")));
        when(solicitacoes.existsByPontoId(7L)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(7L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN07");
        verify(repository, never()).delete(any(PontoMonitoramento.class));
    }

    @Test
    void excluirPontoSemSolicitacoesApaga() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        PontoMonitoramento ponto = pontoDa(uc, "PT-01");
        when(repository.findById(7L)).thenReturn(Optional.of(ponto));
        when(solicitacoes.existsByPontoId(7L)).thenReturn(false);

        service.excluir(7L);

        verify(repository).delete(ponto);
    }

    @Test
    void excluirPontoSoComPedidoDeInstalacaoRecusa() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        when(repository.findById(7L)).thenReturn(Optional.of(pontoDa(uc, "PT-01")));
        when(solicitacoes.existsByPontoId(7L)).thenReturn(false);
        when(instalacoes.existsByPontoId(7L)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(7L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN07");
        verify(repository, never()).delete(any(PontoMonitoramento.class));
    }

    @Test
    void inativarComReservaFuturaRecusa() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        PontoMonitoramento ponto = pontoDa(uc, "PT-01");
        when(repository.findById(7L)).thenReturn(Optional.of(ponto));
        when(solicitacoes.existsByPontoIdAndStatusAndDataUsoGreaterThanEqual(any(), eq(StatusSolicitacao.APROVADA), any()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.inativar(7L, "MANUTENCAO", null))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("QA-13");
        assertThat(ponto.getStatus()).isEqualTo(StatusCadastro.ATIVO);
        verify(repository, never()).save(any());
    }

    @Test
    void inativarSemReservaFuturaInativa() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        PontoMonitoramento ponto = pontoDa(uc, "PT-01");
        when(repository.findById(7L)).thenReturn(Optional.of(ponto));
        when(solicitacoes.existsByPontoIdAndStatusAndDataUsoGreaterThanEqual(any(), eq(StatusSolicitacao.APROVADA), any()))
                .thenReturn(false);

        service.inativar(7L, "MANUTENCAO", null);

        assertThat(ponto.getStatus()).isEqualTo(StatusCadastro.INATIVO);
    }

    @Test
    void editarCopiaOsDadosParaOExistente() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        PontoMonitoramento existente = pontoDa(uc, "PT-01");
        PontoMonitoramento dados = trilha("PT-01", "Nome novo");
        when(repository.findById(7L)).thenReturn(Optional.of(existente));
        when(repository.existsBySiglaIgnoreCaseAndIdNot(eq("PT-01"), any())).thenReturn(false);
        when(repository.saveAndFlush(existente)).thenReturn(existente);

        service.atualizar(7L, dados);

        assertThat(existente.getNome()).isEqualTo("Nome novo");
        verify(repository).saveAndFlush(existente);
    }

    @Test
    void editarParaSiglaDeOutroPontoRecusa() {
        UnidadeConservacao uc = uc(5L, true);
        fiscalLogadoNa(uc);
        PontoMonitoramento existente = pontoDa(uc, "PT-01");
        PontoMonitoramento dados = trilha("PT-02", "Ponto");
        when(repository.findById(7L)).thenReturn(Optional.of(existente));
        when(repository.existsBySiglaIgnoreCaseAndIdNot(eq("PT-02"), any())).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(7L, dados))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("PT-02");
        assertThat(existente.getSigla()).isEqualTo("PT-01");
    }

    @Test
    @SuppressWarnings("unchecked")
    void listarComFiltrosValidosConsultaORepositorio() {
        Pageable pagina = PageRequest.of(0, 20);
        when(repository.findAll(any(Specification.class), eq(pagina))).thenReturn(Page.empty());

        service.listar(Map.of("tipo", "torre_observacao", "disponibilidade", "DISPONIVEL"), pagina);

        verify(repository).findAll(any(Specification.class), eq(pagina));
    }

    @Test
    void listarComTipoInvalidoRecusa() {
        Pageable pagina = PageRequest.of(0, 20);

        assertThatThrownBy(() -> service.listar(Map.of("tipo", "CAVERNA"), pagina))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("CAVERNA");
    }

    @Test
    void listarComUcInvalidaRecusa() {
        Pageable pagina = PageRequest.of(0, 20);

        assertThatThrownBy(() -> service.listar(Map.of("unidadeConservacaoId", "abc"), pagina))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("abc");
    }
}