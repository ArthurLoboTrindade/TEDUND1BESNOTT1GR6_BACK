package br.ucsal.scmaf.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.repository.BaseRepository;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.UsuarioLogado;
import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;


class BaseServiceTest {
	
    static class EntidadeFalsa extends EntidadeBase {
        private final boolean excluivel;
        
        EntidadeFalsa(boolean excluivel) {
            this.excluivel = excluivel;
        }

        @Override
        public void inativar(String motivo) {
            definirStatus(StatusCadastro.INATIVO);
        }

        @Override
        public boolean podeSerExcluida() {
            return excluivel;
        }
    }

    static class ServicoFalso extends BaseService<EntidadeFalsa> {
        String descricaoRecebida;

        ServicoFalso(BaseRepository<EntidadeFalsa> repository) {
            super(repository, "Entidade falsa");
        }

        @Override
        protected void copiarDados(EntidadeFalsa origem, EntidadeFalsa destino) {
        }

        @Override
        protected void aoInativar(EntidadeFalsa entidade, String motivo, String descricao) {
            this.descricaoRecebida = descricao;
            super.aoInativar(entidade, motivo, descricao);
        }
    }

    private BaseRepository<EntidadeFalsa> repository;
    private ServicoFalso servico;
    private AuditoriaService auditoriaService;
    private UsuarioLogado usuarioLogado;
    
    
    @BeforeEach
    @SuppressWarnings("unchecked")
    void preparar() {
        repository = mock(BaseRepository.class);
        auditoriaService = mock(AuditoriaService.class);
        usuarioLogado = mock(UsuarioLogado.class);

        servico = new ServicoFalso(repository);

        when(usuarioLogado.id()).thenReturn(Optional.of(1L));

        servico.setAuditoriaService(auditoriaService);
        servico.setUsuarioLogado(usuarioLogado);
    }
    
    @Test
    void criarRegistraAuditoria() {
        EntidadeFalsa entidade = new EntidadeFalsa(true);
        when(repository.saveAndFlush(entidade)).thenReturn(entidade);

        servico.criar(entidade);

        verify(repository).saveAndFlush(entidade);
        verify(auditoriaService).registrar(
                AcaoAuditoria.CRIACAO,
                entidade,
                Map.of(),
                1L
        );
    }
    
    
    @Test
    void atualizarRegistraAuditoria() {
        EntidadeFalsa existente = new EntidadeFalsa(true);
        EntidadeFalsa nova = new EntidadeFalsa(true);

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.saveAndFlush(existente)).thenReturn(existente);

        servico.atualizar(1L, nova);

        verify(repository).saveAndFlush(existente);
        verify(auditoriaService).registrar(
                eq(AcaoAuditoria.ALTERACAO),
                eq(existente),
                anyMap(),
                eq(1L)
        );
    }
    
    @Test
    void excluirRecusaQuandoEntidadeNaoPodeSerExcluida() { 
        when(repository.findById(1L)).thenReturn(Optional.of(new EntidadeFalsa(false)));

        assertThrows(RegraNegocioException.class, () -> servico.excluir(1L));

        verify(repository, never()).delete(any(EntidadeFalsa.class));

        verify(auditoriaService, never()).registrar(
                any(),
                any(),
                anyMap(),
                any()
        );
    }

    @Test
    void excluirRemoveQuandoEntidadePodeSerExcluida() {
        EntidadeFalsa entidade = new EntidadeFalsa(true);
        when(repository.findById(1L)).thenReturn(Optional.of(entidade));

        servico.excluir(1L);

        verify(repository).delete(entidade);
        verify(repository).flush();

        verify(auditoriaService).registrar(
                eq(AcaoAuditoria.EXCLUSAO),
                eq(entidade),
                anyMap(),
                eq(1L)
        );
    }
    
    @Test
    void buscarPorIdInexistenteLanca404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> servico.buscarPorId(99L)
        );

        verify(auditoriaService, never()).registrar(
                any(),
                any(),
                anyMap(),
                any()
        );
    }

    @Test
    void inativarPassaMotivoEDescricaoPeloGancho() {
        EntidadeFalsa entidade = new EntidadeFalsa(true);
        when(repository.findById(1L)).thenReturn(Optional.of(entidade));

        servico.inativar(1L, "OUTRO", "teste de descricao");

        assertEquals("teste de descricao", servico.descricaoRecebida);
        assertEquals(StatusCadastro.INATIVO, entidade.getStatus());
        verify(repository).save(entidade);

        verify(auditoriaService).registrar(
                eq(AcaoAuditoria.INATIVACAO),
                eq(entidade),
                anyMap(),
                eq(1L)
        );
    }
    
    @Test
    void reativarEntidadeJaAtivaERecusada() {
        when(repository.findById(1L)).thenReturn(Optional.of(new EntidadeFalsa(true)));

        assertThrows(RegraNegocioException.class, () -> servico.reativar(1L));
        verify(repository, never()).save(any());

        verify(auditoriaService, never()).registrar(
                any(),
                any(),
                anyMap(),
                any()
        );
    }
    
    @Test
    void reativarRegistraAuditoria() {
    	EntidadeFalsa entidade = new EntidadeFalsa(true);
    	entidade.inativar(null);

        when(repository.findById(1L)).thenReturn(Optional.of(entidade));

        servico.reativar(1L);

        assertEquals(StatusCadastro.ATIVO, entidade.getStatus());
        verify(repository).save(entidade);

        verify(auditoriaService).registrar(
                eq(AcaoAuditoria.REATIVACAO),
                eq(entidade),
                anyMap(),
                eq(1L)
        );
    }
}