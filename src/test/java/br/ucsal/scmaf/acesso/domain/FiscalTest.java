package br.ucsal.scmaf.acesso.domain;

import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FiscalTest {

    private Fiscal fiscal;

    @BeforeEach
    void preparar() {
        Usuario usuario = new Usuario("fiscal@scmaf.local", "$2b$10$hash", "Fiscal de teste",
                new Contato("fiscal@scmaf.local", null), Set.of(Perfil.COLABORADOR));
        fiscal = new Fiscal(usuario, "F-001", null);
    }

    @Test
    void inativarSemMotivoERecusado() {                      // RN08
        assertThrows(RegraNegocioException.class, () -> fiscal.inativar(null, "sem motivo", 1L));
        assertEquals(StatusCadastro.ATIVO, fiscal.getStatus());
        assertEquals(0, fiscal.getHistorico().size());
    }

    @Test
    void inativarGeraLinhaNoHistorico() {                    // RF23
        fiscal.inativar(MotivoInativacaoFiscal.AFASTAMENTO, "licenca medica", 1L);

        assertEquals(StatusCadastro.INATIVO, fiscal.getStatus());
        assertEquals(1, fiscal.getHistorico().size());
        HistoricoStatusFiscal linha = fiscal.getHistorico().get(0);
        assertEquals(StatusCadastro.ATIVO, linha.getStatusAnterior());
        assertEquals(StatusCadastro.INATIVO, linha.getStatusNovo());
        assertEquals(MotivoInativacaoFiscal.AFASTAMENTO, linha.getMotivo());
        assertEquals("licenca medica", linha.getDescricao());
        assertEquals(1L, linha.getRegistradoPor());
    }

    @Test
    void reativarGeraLinhaNoHistorico() {                    // RF24
        fiscal.inativar(MotivoInativacaoFiscal.OUTRO, null, 1L);
        fiscal.reativar(2L);

        assertEquals(StatusCadastro.ATIVO, fiscal.getStatus());
        assertEquals(2, fiscal.getHistorico().size());
        HistoricoStatusFiscal linha = fiscal.getHistorico().get(1);
        assertEquals(StatusCadastro.INATIVO, linha.getStatusAnterior());
        assertEquals(StatusCadastro.ATIVO, linha.getStatusNovo());
        assertNull(linha.getMotivo());
    }

    @Test
    void inativarComTextoConverteOMotivo() {
        fiscal.inativar("desligamento");
        assertEquals(MotivoInativacaoFiscal.DESLIGAMENTO, fiscal.getHistorico().get(0).getMotivo());
    }

    @Test
    void inativarComTextoInvalidoERecusado() {
        assertThrows(RegraNegocioException.class, () -> fiscal.inativar("FERIAS"));
        assertThrows(RegraNegocioException.class, () -> fiscal.inativar("  "));
    }

    @Test
    void inativarDuasVezesERecusado() {
        fiscal.inativar(MotivoInativacaoFiscal.OUTRO, null, 1L);
        assertThrows(RegraNegocioException.class,
                () -> fiscal.inativar(MotivoInativacaoFiscal.OUTRO, null, 1L));
    }

    @Test
    void usuarioNaoExpoeSenhaNaAuditoria() {                 // RNF21
        assertFalse(fiscal.getUsuario().estadoAtual().containsKey("senhaHash"));
        assertFalse(fiscal.getUsuario().estadoAtual().toString().contains("$2b$10$hash"));
    }
}
