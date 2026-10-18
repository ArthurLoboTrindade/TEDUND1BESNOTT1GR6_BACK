package br.ucsal.scmaf.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RecursoNaoEncontradoException;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.core.repository.BaseRepository;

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

    @BeforeEach
    @SuppressWarnings("unchecked")
    void preparar() {
        repository = mock(BaseRepository.class);
        servico = new ServicoFalso(repository);
    }

    @Test
    void excluirRecusaQuandoEntidadeNaoPodeSerExcluida() { 
        when(repository.findById(1L)).thenReturn(Optional.of(new EntidadeFalsa(false)));

        assertThrows(RegraNegocioException.class, () -> servico.excluir(1L));
        verify(repository, never()).delete(any(EntidadeFalsa.class));    }

    @Test
    void excluirRemoveQuandoEntidadePodeSerExcluida() {
        EntidadeFalsa entidade = new EntidadeFalsa(true);
        when(repository.findById(1L)).thenReturn(Optional.of(entidade));

        servico.excluir(1L);

        verify(repository).delete(entidade);
        verify(repository).flush();
    }

    @Test
    void buscarPorIdInexistenteLanca404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> servico.buscarPorId(99L));
    }

    @Test
    void inativarPassaMotivoEDescricaoPeloGancho() {
        EntidadeFalsa entidade = new EntidadeFalsa(true);
        when(repository.findById(1L)).thenReturn(Optional.of(entidade));

        servico.inativar(1L, "OUTRO", "teste de descricao");

        assertEquals("teste de descricao", servico.descricaoRecebida);
        assertEquals(StatusCadastro.INATIVO, entidade.getStatus());
        verify(repository).save(entidade);
    }

    @Test
    void reativarEntidadeJaAtivaERecusada() {                
        when(repository.findById(1L)).thenReturn(Optional.of(new EntidadeFalsa(true)));

        assertThrows(RegraNegocioException.class, () -> servico.reativar(1L));
        verify(repository, never()).save(any());
    }
}