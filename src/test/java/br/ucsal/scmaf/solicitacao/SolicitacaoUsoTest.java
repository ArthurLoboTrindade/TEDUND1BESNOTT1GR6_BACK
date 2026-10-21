package br.ucsal.scmaf.solicitacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import br.ucsal.scmaf.ponto.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.ucsal.scmaf.acesso.domain.Perfil;
import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.core.domain.Contato;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.domain.StatusSolicitacao;

class SolicitacaoUsoTest {

    private static final LocalDate AMANHA = LocalDate.now().plusDays(1);

    static PontoMonitoramento torre(Long id, String sigla) {
        PontoMonitoramento p = new PontoMonitoramento(sigla, "Torre " + sigla, TipoPonto.TORRE_OBSERVACAO, null,
                new Capacidade(5.0, UnidadeCapacidade.PESSOAS), new Coordenadas(-12.9, -38.5),
                List.of(new Equipamento(TipoEquipamento.CAMERA, "Camera de trilha")),
                List.of(new SoftwareMonitoramento(
                        new DadosSoftware("Monitor", "https://exemplo.org/monitor", TipoLicenca.SOFTWARE_LIVRE, "Contagem"),
                        List.of("Mico-leao-dourado"))));
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    static Usuario usuario(Long id) {
        Usuario u = new Usuario("usuario" + id + "@scmaf.local", "$2a$10$x", "Fulano",
                new Contato("usuario" + id + "@scmaf.local", null), Set.of(Perfil.USUARIO));
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    private static SolicitacaoUso solicitacao(PontoMonitoramento ponto, String inicio, String fim) {
        return new SolicitacaoUso(ponto, usuario(1L), AMANHA, LocalTime.parse(inicio), LocalTime.parse(fim));
    }

    @Test
    void criacaoValidaFicaPendenteComDataDoServidor() {
        SolicitacaoUso s = solicitacao(torre(1L, "T-01"), "07:00", "09:30");

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
        assertThat(s.getDataSolicitacao()).isNotNull();
        assertThat(s.duracaoEmMinutos()).isEqualTo(150);
    }

    @Test
    void pontoInativoNaoRecebeSolicitacao() {
        PontoMonitoramento ponto = torre(1L, "T-01");
        ponto.inativar("MANUTENCAO");

        assertThatThrownBy(() -> solicitacao(ponto, "07:00", "09:30"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void horaFinalMenorOuIgualAInicialERecusada() {
        PontoMonitoramento ponto = torre(1L, "T-01");

        assertThatThrownBy(() -> solicitacao(ponto, "09:00", "09:00"))
                .isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> solicitacao(ponto, "10:00", "09:00"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void dataNoPassadoERecusada() {
        assertThatThrownBy(() -> new SolicitacaoUso(torre(1L, "T-01"), usuario(1L),
                LocalDate.now().minusDays(1), LocalTime.of(7, 0), LocalTime.of(9, 0)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void cancelaSoUmaVez() {
        SolicitacaoUso s = solicitacao(torre(1L, "T-01"), "07:00", "09:30");

        s.cancelar();

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.CANCELADA);
        assertThatThrownBy(s::cancelar).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void alteraEnquantoPendente() {
        SolicitacaoUso s = solicitacao(torre(1L, "T-01"), "07:00", "09:30");
        PontoMonitoramento outro = torre(2L, "T-02");
        LocalDate depois = AMANHA.plusDays(1);

        s.alterar(outro, depois, LocalTime.of(13, 0), LocalTime.of(14, 0));

        assertThat(s.getPonto()).isSameAs(outro);
        assertThat(s.getDataUso()).isEqualTo(depois);
        assertThat(s.getHoraInicio()).isEqualTo(LocalTime.of(13, 0));
        assertThat(s.getHoraFim()).isEqualTo(LocalTime.of(14, 0));
    }

    @Test
    void naoAlteraDepoisDeCancelada() {
        PontoMonitoramento ponto = torre(1L, "T-01");
        SolicitacaoUso s = solicitacao(ponto, "07:00", "09:30");
        s.cancelar();

        assertThatThrownBy(() -> s.alterar(ponto, AMANHA, LocalTime.of(13, 0), LocalTime.of(14, 0)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoAlteraComHorarioInvalido() {
        PontoMonitoramento ponto = torre(1L, "T-01");
        SolicitacaoUso s = solicitacao(ponto, "07:00", "09:30");

        assertThatThrownBy(() -> s.alterar(ponto, AMANHA, LocalTime.of(14, 0), LocalTime.of(13, 0)))
                .isInstanceOf(RegraNegocioException.class);
        assertThat(s.getHoraInicio()).isEqualTo(LocalTime.of(7, 0));
    }

    @Test
    void horariosQueSoSeEncostamNaoConflitam() {
        PontoMonitoramento ponto = torre(1L, "T-01");

        assertThat(solicitacao(ponto, "07:00", "09:30").conflitaCom(solicitacao(ponto, "09:30", "11:00"))).isFalse();
    }

    @Test
    void horariosSobrepostosNoMesmoPontoConflitam() {
        PontoMonitoramento ponto = torre(1L, "T-01");

        assertThat(solicitacao(ponto, "07:00", "09:30").conflitaCom(solicitacao(ponto, "09:00", "11:00"))).isTrue();
    }

    @Test
    void pontosDiferentesNaoConflitam() {
        assertThat(solicitacao(torre(1L, "T-01"), "07:00", "09:30")
                .conflitaCom(solicitacao(torre(2L, "T-02"), "07:00", "09:30"))).isFalse();
    }

    // ---------- SOLIC-004: transicoes ----------

    @Test
    void naoAprovaDuasVezes() {
        SolicitacaoUso s = solicitacao(torre(1L, "T-01"), "07:00", "09:30");
        s.aprovar(usuario(5L));

        assertThatThrownBy(() -> s.aprovar(usuario(5L))).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoReprovaDepoisDeAprovada() {
        SolicitacaoUso s = solicitacao(torre(1L, "T-01"), "07:00", "09:30");
        s.aprovar(usuario(5L));

        assertThatThrownBy(() -> s.reprovar(usuario(5L), "motivo")).isInstanceOf(RegraNegocioException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.APROVADA);
    }

    @Test
    void naoCancelaDepoisDeAprovada() { // QA-14
        SolicitacaoUso s = solicitacao(torre(1L, "T-01"), "07:00", "09:30");
        s.aprovar(usuario(5L));

        assertThatThrownBy(s::cancelar).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoConfirmaLiberacaoSemAprovar() {
        SolicitacaoUso s = solicitacao(torre(1L, "T-01"), "07:00", "09:30");

        assertThatThrownBy(s::confirmarLiberacao).isInstanceOf(RegraNegocioException.class);
        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.PENDENTE);
    }

    @Test
    void confirmarLiberacaoConcluiEDevolveOPonto() {
        PontoMonitoramento ponto = torre(1L, "T-01");
        SolicitacaoUso s = solicitacao(ponto, "07:00", "09:30");
        s.aprovar(usuario(5L));
        ponto.reservar();

        s.confirmarLiberacao();

        assertThat(s.getStatus()).isEqualTo(StatusSolicitacao.CONCLUIDA);
        assertThat(s.getDataLiberacao()).isNotNull();
        assertThat(ponto.getDisponibilidade()).isEqualTo(StatusDisponibilidade.DISPONIVEL);
        assertThatThrownBy(s::confirmarLiberacao).isInstanceOf(RegraNegocioException.class);
    }
}
