package br.ucsal.scmaf.ponto.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.ucsal.scmaf.core.domain.StatusCadastro;
import br.ucsal.scmaf.core.exception.RegraNegocioException;

class PontoMonitoramentoTest {

    private static Equipamento camera() {
        return new Equipamento(TipoEquipamento.CAMERA, "Camera norte");
    }

    private static SoftwareMonitoramento software() {
        return new SoftwareMonitoramento(
                new DadosSoftware("FaunaCam", "https://exemplo.org/a", TipoLicenca.SOFTWARE_LIVRE, "Aves"),
                List.of("Arara-azul"));
    }

    private static PontoMonitoramento ponto(TipoPonto tipo, List<Equipamento> equipamentos,
            List<SoftwareMonitoramento> softwares) {
        return new PontoMonitoramento("PT-01", "Ponto de teste", tipo, "Descricao",
                new Capacidade(10.0, UnidadeCapacidade.PESSOAS), new Coordenadas(-12.9, -38.5),
                equipamentos, softwares);
    }

    private static PontoMonitoramento trilha() {
        return ponto(TipoPonto.TRILHA_PESQUISA, List.of(), List.of());
    }

    @Test
    void nasceAtivoEDisponivel() {
        PontoMonitoramento ponto = trilha();

        assertThat(ponto.getStatus()).isEqualTo(StatusCadastro.ATIVO);
        assertThat(ponto.getDisponibilidade()).isEqualTo(StatusDisponibilidade.DISPONIVEL);
        assertThat(ponto.estaDisponivel()).isTrue();
    }

    @Test
    void trilhaSemEquipamentosESoftwaresAceita() {
        assertThat(trilha().getEquipamentos()).isEmpty();
    }

    @Test
    void torreSemEquipamentoRecusa() {
        assertThatThrownBy(() -> ponto(TipoPonto.TORRE_OBSERVACAO, List.of(), List.of(software())))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN16");
    }

    @Test
    void postoSemSoftwareRecusa() {
        assertThatThrownBy(() -> ponto(TipoPonto.POSTO_FISCALIZACAO, List.of(camera()), List.of()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN16");
    }

    @Test
    void torreComEquipamentoESoftwareAceita() {
        PontoMonitoramento torre = ponto(TipoPonto.TORRE_OBSERVACAO, List.of(camera()), List.of(software()));

        assertThat(torre.getEquipamentos()).hasSize(1);
        assertThat(torre.getSoftwares()).hasSize(1);
    }

    @Test
    void editarParaTorreSemEquipamentoRecusa() {
        PontoMonitoramento ponto = trilha();

        assertThatThrownBy(() -> ponto.atualizarDados("PT-01", "Ponto", TipoPonto.TORRE_OBSERVACAO, null,
                null, null, List.of(), List.of()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN16");
    }

    @Test
    void reservarDeixaIndisponivelELiberarDevolve() {
        PontoMonitoramento ponto = trilha();

        ponto.reservar();
        assertThat(ponto.getDisponibilidade()).isEqualTo(StatusDisponibilidade.INDISPONIVEL);

        ponto.liberar();
        assertThat(ponto.getDisponibilidade()).isEqualTo(StatusDisponibilidade.DISPONIVEL);
    }

    @Test
    void reservarPontoJaReservadoRecusa() {
        PontoMonitoramento ponto = trilha();
        ponto.reservar();

        assertThatThrownBy(ponto::reservar).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void reservarPontoInativoRecusa() {
        PontoMonitoramento ponto = trilha();
        ponto.inativar("MANUTENCAO");

        assertThatThrownBy(ponto::reservar).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void inativarGuardaOMotivo() {
        PontoMonitoramento ponto = trilha();

        ponto.inativar("area_embargada");

        assertThat(ponto.getStatus()).isEqualTo(StatusCadastro.INATIVO);
        assertThat(ponto.getMotivoInativacao()).isEqualTo(MotivoInativacaoPonto.AREA_EMBARGADA);
    }

    @Test
    void inativarComMotivoInvalidoRecusa() {
        PontoMonitoramento ponto = trilha();

        assertThatThrownBy(() -> ponto.inativar("FERIAS"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("MANUTENCAO");
        assertThat(ponto.getStatus()).isEqualTo(StatusCadastro.ATIVO);
    }

    @Test
    void vincularUnidadeNulaRecusa() {
        assertThatThrownBy(() -> trilha().vincularUnidade(null))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void reativarLimpaOMotivo() {
        PontoMonitoramento ponto = trilha();
        ponto.inativar("OUTRO");

        ponto.reativar();

        assertThat(ponto.getStatus()).isEqualTo(StatusCadastro.ATIVO);
        assertThat(ponto.getMotivoInativacao()).isNull();
    }
}