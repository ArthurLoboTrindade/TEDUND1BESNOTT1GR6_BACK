package br.ucsal.scmaf.cadastro.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.exception.RegraNegocioException;

class OrgaoAmbientalGestorTest {

    private Responsavel pessoa(String nome) {
        return new Responsavel(nome, null, null, null);
    }

    private OrgaoAmbientalGestor orgao() {
        return new OrgaoAmbientalGestor("IBAMA", "Instituto", null, pessoa("Diretor"));
    }

    @Test
    void diretorNuloOuEmBrancoERecusado() { 
        OrgaoAmbientalGestor oag = orgao();

        assertThrows(RegraNegocioException.class, () -> oag.definirDiretorGeral(null));
        assertThrows(RegraNegocioException.class, () -> oag.definirDiretorGeral(pessoa(" ")));
    }

    @Test
    void coordenadoriaComNomeRepetidoERecusada() {
        OrgaoAmbientalGestor oag = orgao();
        oag.adicionarCoordenadoria(new Coordenadoria("Fiscalização", null));

        assertThrows(RegraNegocioException.class,
                () -> oag.adicionarCoordenadoria(new Coordenadoria("fiscalização", null)));
    }

    @Test
    void inativarDuasVezesERecusado() {
        OrgaoAmbientalGestor oag = orgao();

        oag.inativar("OUTRO");

        assertThrows(RegraNegocioException.class, () -> oag.inativar("OUTRO"));
    }
}