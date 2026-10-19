package br.ucsal.scmaf.solicitacao.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.time.Duration;
import br.ucsal.scmaf.core.exception.RegraNegocioException;


public record JanelaUso(LocalDate data, LocalTime inicio, LocalTime fim) {

    
    public JanelaUso {
        if (data == null){
            throw new RegraNegocioException("A data não pode ser nula");
        }
        if (inicio == null){
            throw new RegraNegocioException("A hora de início não pode ser nula");
        }
        if (fim == null){
            throw new RegraNegocioException("A hora de fim não pode ser nula");
        }

        if (!fim.isAfter(inicio)) {
            throw new RegraNegocioException("A hora de fim deve ser maior que a hora de início. A janela fica no mesmo dia e não pode cruzar a meia-noite");
        }
    }
    public boolean estaNoPassado(LocalDateTime agora) {
        Objects.requireNonNull(agora, "agora");
        LocalDateTime inicioDateTime = LocalDateTime.of(this.data, this.inicio);
    return inicioDateTime.isBefore(agora);
    }

    public long duracaoEmMinutos(){
        return Duration.between(inicio, fim).toMinutes(); 
    }
    
    public boolean conflitaCom(JanelaUso outra) {
        return this.data.equals(outra.data) && (this.inicio.isBefore(outra.fim) && this.fim.isAfter(outra.inicio));
    }
}