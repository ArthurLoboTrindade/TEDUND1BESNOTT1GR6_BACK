package br.ucsal.scmaf.ponto.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.Capacidade;
import br.ucsal.scmaf.ponto.domain.Coordenadas;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.domain.UnidadeCapacidade;
import br.ucsal.scmaf.ponto.repository.PontoRepository;


import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.UsuarioLogado;

@ExtendWith(MockitoExtension.class)
class PontoServiceTest {

    @Mock
    PontoRepository repository;

    PontoService service;
    
    AuditoriaService auditoriaService;
    UsuarioLogado usuarioLogado;
    
    @BeforeEach
    void criarService() {
        service = new PontoService(repository);

        auditoriaService = mock(AuditoriaService.class);
        usuarioLogado = mock(UsuarioLogado.class);


        service.setAuditoriaService(auditoriaService);
        service.setUsuarioLogado(usuarioLogado);
    }

    private static PontoMonitoramento trilha(String sigla, String nome) {
        return new PontoMonitoramento(sigla, nome, TipoPonto.TRILHA_PESQUISA, null,
                new Capacidade(10.0, UnidadeCapacidade.PESSOAS), new Coordenadas(-12.9, -38.5),
                List.of(), List.of());
    }

    @Test
    void criarComSiglaNovaSalva() {
        PontoMonitoramento novo = trilha("PT-01", "Trilha norte");
        when(repository.existsBySiglaIgnoreCase("PT-01")).thenReturn(false);
        when(repository.saveAndFlush(novo)).thenReturn(novo);
        
        assertThat(service.criar(novo)).isSameAs(novo);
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
    void editarCopiaOsDadosParaOExistente() {
        PontoMonitoramento existente = trilha("PT-01", "Nome antigo");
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
        PontoMonitoramento existente = trilha("PT-01", "Ponto");
        PontoMonitoramento dados = trilha("PT-02", "Ponto");
        when(repository.findById(7L)).thenReturn(Optional.of(existente));
        when(repository.existsBySiglaIgnoreCaseAndIdNot(eq("PT-02"), any())).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(7L, dados)).isInstanceOf(RegraNegocioException.class);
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
}