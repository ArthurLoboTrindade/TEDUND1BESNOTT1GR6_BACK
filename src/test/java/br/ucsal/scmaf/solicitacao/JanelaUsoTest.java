package br.ucsal.scmaf.solicitacao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

import br.ucsal.scmaf.solicitacao.domain.JanelaUso;

import org.junit.jupiter.api.Test;
import br.ucsal.scmaf.core.exception.RegraNegocioException;
import static org.junit.jupiter.api.Assertions.*;

public class JanelaUsoTest {
    
    private final LocalDate dataTeste = LocalDate.of(2026, 3, 13);

    @Test 
    void Caso1_JanelaVálida(){
        JanelaUso janela = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        assertEquals(150, janela.duracaoEmMinutos());
    }

    @Test 
    void Caso2_fimAntesDoInicio(){
       assertThrows(RegraNegocioException.class, () -> new JanelaUso(dataTeste, LocalTime.of(9, 30), LocalTime.of(7, 0)));
    }

    @Test 
    void Caso3_fimIgualAoInicio(){
        assertThrows(RegraNegocioException.class, () -> new JanelaUso(dataTeste, LocalTime.of(8, 0), LocalTime.of(8, 0)));
    }

    @Test 
    void Caso4_valoresNulos(){
        assertAll(
            () -> assertThrows(RegraNegocioException.class, () -> new JanelaUso(null, LocalTime.of(7, 0), LocalTime.of(9, 30))),
            () -> assertThrows(RegraNegocioException.class, () -> new JanelaUso(dataTeste, null, LocalTime.of(9, 30))),
            () -> assertThrows(RegraNegocioException.class, () -> new JanelaUso(dataTeste, LocalTime.of(7, 0), null))              
        );
    }

    @Test 
    void Caso5_estaNoPassadoFalso(){
        JanelaUso janela = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        LocalDateTime agora = LocalDateTime.of(2026, 3, 12, 10, 0);
        assertFalse(janela.estaNoPassado(agora));
    }
    @Test 
    void Caso6_estaNoPassadoTrue(){
        JanelaUso janela = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        LocalDateTime agora = LocalDateTime.of(2026, 3, 14, 8, 0);
        assertTrue(janela.estaNoPassado(agora));
    }
    @Test
    void caso7_estaNoPassadoFalsoMesmoDia() {
        JanelaUso janela = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        LocalDateTime agora = LocalDateTime.of(2026, 3, 13, 6, 0);
        assertFalse(janela.estaNoPassado(agora));
    }

    @Test
    void caso8_estaNoPassadoTrueJaComecou() {
        JanelaUso janela = new JanelaUso(dataTeste, LocalTime.of(7, 0), LocalTime.of(9, 30));
        LocalDateTime agora = LocalDateTime.of(2026, 3, 13, 7, 30);
        assertTrue(janela.estaNoPassado(agora));
    }

    @Test
    void caso9_cruzaMeiaNoite() {
        RegraNegocioException exception = assertThrows(RegraNegocioException.class, 
            () -> new JanelaUso(dataTeste, LocalTime.of(23, 0), LocalTime.of(0, 30)));
           String mensagem = exception.getMessage().toLowerCase();
        assertTrue(mensagem.contains("meia-noite"), "A mensagem de erro deve conter 'meia-noite'");
    }
    
}
