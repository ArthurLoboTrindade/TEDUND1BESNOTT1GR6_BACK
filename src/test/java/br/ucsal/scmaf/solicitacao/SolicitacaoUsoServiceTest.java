package br.ucsal.scmaf.solicitacao;

import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.torre;
import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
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

    SolicitacaoUsoService service;

    @BeforeEach
    void preparar() {
        service = new SolicitacaoUsoService(solicitacoes, pontos, usuarios);
    }

    private static SolicitacaoUsoRequestDTO pedido(Long pontoId) {
        return new SolicitacaoUsoRequestDTO(pontoId, AMANHA, LocalTime.of(7, 0), LocalTime.of(9, 0));
    }

    /** Solicitacao pendente do usuario 1. */
    private static SolicitacaoUso doUsuario1() {
        return new SolicitacaoUso(torre(1L, "T-01"), usuario(1L), AMANHA, LocalTime.of(7, 0), LocalTime.of(9, 0));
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
}
