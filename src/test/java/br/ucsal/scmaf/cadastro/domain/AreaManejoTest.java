package br.ucsal.scmaf.cadastro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;

class AreaManejoTest {

    private Responsavel pessoa(String nome) {
        return new Responsavel(nome, null, null, null);
    }

    private UnidadeConservacao uc() {
        OrgaoAmbientalGestor orgao = new OrgaoAmbientalGestor("IBAMA", "Instituto", null, pessoa("Diretor"));
        return new UnidadeConservacao("PARNA", "Parque", null, pessoa("Gestor"), orgao);
    }

    private AreaManejo area(TipoManejo... tipos) {
        return new AreaManejo("am 01", "Area", pessoa("Ana"), uc(), Set.of(tipos));
    }

    @Test
    void responsavelNuloOuEmBrancoERecusado() {
        AreaManejo area = area(new TipoManejo("Pesquisa", null));

        assertThrows(RegraNegocioException.class, () -> area.definirResponsavelTecnico(null));
        assertThrows(RegraNegocioException.class, () -> area.definirResponsavelTecnico(pessoa(" ")));
    }

    @Test
    void semTipoDeManejoERecusada() {
        assertThrows(RegraNegocioException.class,
                () -> new AreaManejo("AM01", "Area", pessoa("Ana"), uc(), Set.of()));
    }

    @Test
    void naoRemoveOUltimoTipo() {
        TipoManejo pesquisa = new TipoManejo("Pesquisa", null);
        AreaManejo area = area(pesquisa);

        assertThrows(RegraNegocioException.class, () -> area.removerTipoManejo(pesquisa));
        assertEquals(1, area.getTiposManejo().size());
    }

    @Test
    void semUcERecusada() {
        assertThrows(RegraNegocioException.class,
                () -> new AreaManejo("AM01", "Area", pessoa("Ana"), null, Set.of(new TipoManejo("Pesquisa", null))));
    }

    @Test
    void siglaEGuardadaSemEspacosEmMaiusculas() {
        assertEquals("AM01", area(new TipoManejo("Pesquisa", null)).getSigla());
    }

    @Test
    void inativarDuasVezesERecusado() {
        AreaManejo area = area(new TipoManejo("Pesquisa", null));

        area.inativar(null);

        assertEquals(StatusCadastro.INATIVO, area.getStatus());
        assertThrows(RegraNegocioException.class, () -> area.inativar(null));
    }
}