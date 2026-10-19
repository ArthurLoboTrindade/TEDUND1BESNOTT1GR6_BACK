package br.ucsal.scmaf.solicitacao;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;


import org.junit.jupiter.api.Test;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import br.ucsal.scmaf.solicitacao.domain.JanelaUso;
import br.ucsal.scmaf.solicitacao.service.ValidadorSobreposicao;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;  
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class ValidadorSobreposicaoTest {
    private final ValidadorSobreposicao validador = new ValidadorSobreposicao();
    private final LocalDate dataTeste = LocalDate.of(2026, 3, 13);


    @Test
    void devePermitirRservaQuandoNaoTerConflitos() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(10, 0), LocalTime.of(11, 0));
        JanelaUso aprovada = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));

    assertDoesNotThrow(() -> validador.validar(nova, List.of(aprovada)));
    }

    @Test 
    void devePermirtirHorariosQueApenasSeEncostamnoLimite(){
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(9, 30), LocalTime.of(11, 0));
        JanelaUso aprovada = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));

        assertDoesNotThrow(() -> validador.validar(nova, List.of(aprovada)));
    }

    @Test
    void deveLancarExcecaoQuandoHouverConflito() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(9, 0), LocalTime.of(11, 0));
        JanelaUso aprovada = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> validador.validar(nova, List.of(aprovada)));

        String mensagemEsperada = "Conflito com reserva já aprovada em 13/03/2026 das 07:00 às 09:30";
        assertEquals(mensagemEsperada, exception.getMessage());
    }
    @Test
    void deveGerarConflitoCobreExistenteInteira() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(6, 0), LocalTime.of(11, 0));
        JanelaUso existente = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertThrows(RegraNegocioException.class, () -> validador.validar(nova, List.of(existente)));
    }

    @Test
    void deveGerarConflitoDentroDaExistente() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(7, 30), LocalTime.of(9, 0));
        JanelaUso existente = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertThrows(RegraNegocioException.class, () -> validador.validar(nova, List.of(existente)));
    }

    @Test
    void deveGerarConflitoHorarioIdentico() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        JanelaUso existente = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertThrows(RegraNegocioException.class, () -> validador.validar(nova, List.of(existente)));
    }

    @Test
    void devePermitirOutraData() {
        LocalDate outraData = LocalDate.of(2026, 3, 14);
        JanelaUso nova = new JanelaUso(outraData, LocalTime.of(7, 0), LocalTime.of(9, 30));
        JanelaUso existente = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertDoesNotThrow(() -> validador.validar(nova, List.of(existente)));
    }
    @Test
    void devePermitirColecaoVazia() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertDoesNotThrow(() -> validador.validar(nova, Collections.emptyList()));
    }
    @Test
    void deveGerarConflitoSobreposicaoInicio() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(6, 30), LocalTime.of(8, 0));
        JanelaUso existente = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertThrows(RegraNegocioException.class, () -> validador.validar(nova, List.of(existente)));
    }
    @Test
    void deveGerarConflitoSobreposicaoFim() {
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(9, 0), LocalTime.of(10, 0));
        JanelaUso existente = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertThrows(RegraNegocioException.class, () -> validador.validar(nova, List.of(existente)));
    }


    @Test
    void devePermitirQuandoTerminaExatamenteNoInicioDaExistente() {   // caso 7
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(5, 0), LocalTime.of(7, 0));
        JanelaUso existente = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertDoesNotThrow(() -> validador.validar(nova, List.of(existente)));
    }

    @Test
    void deveGerarConflitoComASegundaDeDuasExistentes() {            // caso 10
        JanelaUso nova = new JanelaUso(dataTeste, LocalTime.of(14, 0), LocalTime.of(16, 0));
        JanelaUso primeira = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        JanelaUso segunda = new JanelaUso(dataTeste, LocalTime.of(13, 0), LocalTime.of(15, 0));

        RegraNegocioException e = assertThrows(RegraNegocioException.class,
                () -> validador.validar(nova, List.of(primeira, segunda)));
        assertEquals("Conflito com reserva já aprovada em 13/03/2026 das 13:00 às 15:00", e.getMessage());
    }
}
