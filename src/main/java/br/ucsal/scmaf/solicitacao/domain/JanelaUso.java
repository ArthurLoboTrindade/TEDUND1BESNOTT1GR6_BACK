package br.ucsal.scmaf.solicitacao.domain;

import java.time.LocalDate;
import java.time.LocalTime;


public record JanelaUso(LocalDate data, LocalTime inicio, LocalTime fim) {

    public boolean conflitaCom(JanelaUso outra) {
        return this.data.equals(outra.data) && (this.inicio.isBefore(outra.fim) && this.fim.isAfter(outra.inicio));
    }
}