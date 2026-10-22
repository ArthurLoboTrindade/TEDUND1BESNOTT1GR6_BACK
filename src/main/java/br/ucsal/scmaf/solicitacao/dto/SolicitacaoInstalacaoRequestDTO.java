package br.ucsal.scmaf.solicitacao.dto;

import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

public record SolicitacaoInstalacaoRequestDTO(
        @NotNull(message = "O ID do ponto é obrigatório.") Long pontoId,
        Set<@NotNull TipoEquipamento> equipamentos,
        List<@NotNull @Valid Software> softwares) {

    /** RNF15: URL so http/https, igual ao PontoRequest. */
    public record Software(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Size(max = 500)
            @Pattern(regexp = "(?i)^https?://\\S+$", message = "deve comecar com http:// ou https://") String urlDownload,
            @NotNull TipoLicenca tipoLicenca,
            @Size(max = 500) String objetivo) {
    }
}
