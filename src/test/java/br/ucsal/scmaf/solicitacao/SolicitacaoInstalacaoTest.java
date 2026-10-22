package br.ucsal.scmaf.solicitacao;

import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.torre;
import static br.ucsal.scmaf.solicitacao.SolicitacaoUsoTest.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoInstalacao;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

class SolicitacaoInstalacaoTest {

    static DadosSoftware software(String nome, String url) {
        return new DadosSoftware(nome, url, TipoLicenca.SOFTWARE_LIVRE, "Contagem");
    }

    private static SolicitacaoInstalacao comCamera(PontoMonitoramento ponto) {
        return new SolicitacaoInstalacao(ponto, usuario(1L), Set.of(TipoEquipamento.CAMERA), List.of());
    }

    @Test
    void criaSoComEquipamentoFicaPendente() {
        SolicitacaoInstalacao s = comCamera(torre(1L, "T-01"));

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
        assertThat(s.getDataSolicitacao()).isNotNull();
        assertThat(s.getEquipamentos()).containsExactly(TipoEquipamento.CAMERA);
    }

    @Test
    void criaSoComSoftwareEComMaisDeUm() {
        SolicitacaoInstalacao s = new SolicitacaoInstalacao(torre(1L, "T-01"), usuario(1L), null,
                List.of(software("Monitor", "https://exemplo.org/m"), software("Contador", "http://exemplo.org/c")));

        assertThat(s.getSoftwares()).hasSize(2);
        assertThat(s.getEquipamentos()).isEmpty();
    }

    @Test
    void semEquipamentoESemSoftwareERecusada() { // QA-04
        PontoMonitoramento ponto = torre(1L, "T-01");

        assertThatThrownBy(() -> new SolicitacaoInstalacao(ponto, usuario(1L), null, null))
                .isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> new SolicitacaoInstalacao(ponto, usuario(1L), Set.of(), List.of()))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void urlSemHttpERecusada() { // RNF15
        assertThatThrownBy(() -> new SolicitacaoInstalacao(torre(1L, "T-01"), usuario(1L), null,
                List.of(software("Monitor", "ftp://exemplo.org/m"))))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void pontoInativoNaoRecebeSolicitacao() { // RN20
        PontoMonitoramento ponto = torre(1L, "T-01");
        ponto.inativar("MANUTENCAO");

        assertThatThrownBy(() -> comCamera(ponto)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void alteraEnquantoPendente() { // RF53
        SolicitacaoInstalacao s = comCamera(torre(1L, "T-01"));
        PontoMonitoramento outro = torre(2L, "T-02");

        s.alterar(outro, Set.of(TipoEquipamento.SENSOR), List.of(software("Monitor", "https://exemplo.org/m")));

        assertThat(s.getPonto()).isSameAs(outro);
        assertThat(s.getEquipamentos()).containsExactly(TipoEquipamento.SENSOR);
        assertThat(s.getSoftwares()).hasSize(1);
    }

    @Test
    void naoAlteraParaVazioEMantemOAnterior() { // QA-04
        PontoMonitoramento ponto = torre(1L, "T-01");
        SolicitacaoInstalacao s = comCamera(ponto);

        assertThatThrownBy(() -> s.alterar(ponto, Set.of(), List.of())).isInstanceOf(RegraNegocioException.class);
        assertThat(s.getEquipamentos()).containsExactly(TipoEquipamento.CAMERA);
    }

    @Test
    void naoAlteraDepoisDeCancelada() { // RN19
        PontoMonitoramento ponto = torre(1L, "T-01");
        SolicitacaoInstalacao s = comCamera(ponto);
        s.cancelar();

        assertThatThrownBy(() -> s.alterar(ponto, Set.of(TipoEquipamento.SENSOR), null))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void cancelaSoUmaVez() { // QA-14
        SolicitacaoInstalacao s = comCamera(torre(1L, "T-01"));

        s.cancelar();

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.CANCELADA);
        assertThatThrownBy(s::cancelar).isInstanceOf(RegraNegocioException.class);
    }
}