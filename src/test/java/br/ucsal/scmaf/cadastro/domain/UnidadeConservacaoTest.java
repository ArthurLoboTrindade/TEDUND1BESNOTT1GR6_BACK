package br.ucsal.scmaf.cadastro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.exception.RegraNegocioException;

class UnidadeConservacaoTest {

    private Responsavel pessoa(String nome) {
        return new Responsavel(nome, null, null, null);
    }

    private OrgaoAmbientalGestor orgao() {
        return new OrgaoAmbientalGestor("IBAMA", "Instituto", null, pessoa("Diretor"));
    }

    @Test
    void gestorNuloOuEmBrancoERecusado() { 
        UnidadeConservacao uc = new UnidadeConservacao();

        assertThrows(RegraNegocioException.class, () -> uc.definirGestor(null));
        assertThrows(RegraNegocioException.class, () -> uc.definirGestor(pessoa(" ")));
    }

    @Test
    void ucSemOrgaoERecusada() { 
        UnidadeConservacao uc = new UnidadeConservacao();

        assertThrows(RegraNegocioException.class, () -> uc.vincularAoOrgao(null));
    }

    @Test
    void siglaEGuardadaSemEspacosEmMaiusculas() {
        UnidadeConservacao uc = new UnidadeConservacao(
                "parna cd", "Parque", null, pessoa("Ana"), orgao());

        assertEquals("PARNACD", uc.getSigla());
    }

    @Test
    void inativarDuasVezesERecusado() {
        UnidadeConservacao uc = new UnidadeConservacao(
                "PARNA", "Parque", null, pessoa("Ana"), orgao());

        uc.inativar("OUTRO");

        assertThrows(RegraNegocioException.class, () -> uc.inativar("OUTRO"));
    }
}
