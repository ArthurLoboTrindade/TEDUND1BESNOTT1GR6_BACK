package br.ucsal.scmaf.solicitacao;

import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.torre;
import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.ucsal.scmaf.acesso.repository.FiscalRepository;
import br.ucsal.scmaf.acesso.repository.UsuarioRepository;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.ponto.repository.PontoRepository;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoResponseDTO;
import br.ucsal.scmaf.solicitacao.repository.SolicitacaoInstalacaoRepository;
import br.ucsal.scmaf.solicitacao.service.SolicitacaoInstalacaoService;

@ExtendWith(MockitoExtension.class)
class SolicitacaoInstalacaoServiceTest {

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

    private static SolicitacaoInstalacaoRequestDTO pedido(Long pontoId) {
        return new SolicitacaoInstalacaoRequestDTO(pontoId, Set.of(TipoEquipamento.CAMERA),
                List.of(new SolicitacaoInstalacaoRequestDTO.Software("Monitor", "https://exemplo.org/m",
                        TipoLicenca.SOFTWARE_LIVRE, "Contagem")));
    }

    /** Solicitacao pendente do usuario 1. */
    private static SolicitacaoInstalacao doUsuario1() {
        return new SolicitacaoInstalacao(torre(1L, "T-01"), usuario(1L), Set.of(TipoEquipamento.CAMERA), List.of());
    }

    @Test
    void criarPreencheSolicitanteEFicaPendente() { // RF52, RN22
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario(1L)));
        when(pontos.findById(1L)).thenReturn(Optional.of(torre(1L, "T-01")));
        when(solicitacoes.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        SolicitacaoInstalacaoResponseDTO resposta = service.criar(pedido(1L), 1L);

        assertThat(resposta.status()).isEqualTo(StatusSolicitacao.PENDENTE);
        assertThat(resposta.solicitanteId()).isEqualTo(1L);
        assertThat(resposta.softwares()).hasSize(1);
        assertThat(resposta.equipamentos()).containsExactly(TipoEquipamento.CAMERA);
        verify(auditoria).registrar(eq(AcaoAuditoria.CRIACAO), any(), any(), eq(1L));
    }

    @Test
    void criarComPontoInexistenteResponde404() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario(1L)));
        when(pontos.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(pedido(99L), 1L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void editarDeOutroUsuarioResponde404() { // RN18
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(doUsuario1()));

        assertThatThrownBy(() -> service.editar(10L, pedido(1L), 2L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void cancelarDeOutroUsuarioResponde404() { // RN18
        SolicitacaoInstalacao s = doUsuario1();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> service.cancelar(10L, 2L)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void editarDoProprioUsuarioDevolveDadosNovos() { // RF53
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(doUsuario1()));
        when(pontos.findById(2L)).thenReturn(Optional.of(torre(2L, "T-02")));

        SolicitacaoInstalacaoResponseDTO resposta = service.editar(10L, pedido(2L), 1L);

        assertThat(resposta.pontoSigla()).isEqualTo("T-02");
        assertThat(resposta.softwares()).hasSize(1);
        verify(auditoria).registrar(eq(AcaoAuditoria.ALTERACAO), any(), any(), eq(1L));
    }

    @Test
    void cancelarDoProprioUsuario() { // RF53, QA-14
        SolicitacaoInstalacao s = doUsuario1();
        when(solicitacoes.findById(10L)).thenReturn(Optional.of(s));

        service.cancelar(10L, 1L);

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.CANCELADA);
        verify(auditoria).registrar(eq(AcaoAuditoria.CANCELAMENTO), eq(s), any(), eq(1L));
    }

    @Test
    void listarBuscaPeloUsuarioLogado() { // RF54
        when(solicitacoes.findBySolicitanteId(1L)).thenReturn(List.of(doUsuario1()));

        assertThat(service.listarDoUsuario(1L)).hasSize(1);
        verify(solicitacoes).findBySolicitanteId(1L);
    }
}
