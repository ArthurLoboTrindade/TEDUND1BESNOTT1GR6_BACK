package br.ucsal.scmaf.solicitacao.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record SolicitacaoUsoRequestDTO(
    @NotNull(message = "O ID do ponto é obrigatório.")
    Long pontoId,

    @NotNull(message = "A data de uso é obrigatória.")
    LocalDate dataUso,

    @NotNull(message = "A hora inicial é obrigatória.")
    LocalTime horaInicio,

    @NotNull(message = "A hora final é obrigatória.")
    LocalTime horaFim
) {
    
}
