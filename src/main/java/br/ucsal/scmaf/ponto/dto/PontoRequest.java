package br.ucsal.scmaf.ponto.dto;

import java.util.List;

import br.ucsal.scmaf.ponto.domain.TipoEquipamento;
import br.ucsal.scmaf.ponto.domain.TipoLicenca;
import br.ucsal.scmaf.ponto.domain.TipoPonto;
import br.ucsal.scmaf.ponto.domain.UnidadeCapacidade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST e do PUT de /api/pontos (RF32).
 * Validacao de formato aqui (400 com a lista de campos); regras de negocio na entidade e no service (422).
 * PENDENTE: ucId (RN06), quando a UC existir.
 */
public record PontoRequest(
        @NotBlank @Size(max = 20) String sigla,
        @NotBlank @Size(max = 120) String nome,
        @NotNull TipoPonto tipo,
        @Size(max = 500) String descricao,
        @NotNull @Valid CapacidadeDados capacidade,
        @NotNull @Valid CoordenadasDados coordenadas,
        List<@Valid EquipamentoDados> equipamentos,
        List<@Valid SoftwareDados> softwares) {

    public record CapacidadeDados(
            @NotNull @Positive Double valor,
            @NotNull UnidadeCapacidade unidade) {
    }

    /** RNF27: latitude -90 a 90, longitude -180 a 180. */
    public record CoordenadasDados(
            @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
            @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude) {
    }

    public record EquipamentoDados(
            @NotNull TipoEquipamento tipo,
            @Size(max = 255) String descricao) {
    }

    /** RF34 e RNF15: URL so http/https (tambem conferido na entidade). */
    public record SoftwareDados(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Size(max = 500) @Pattern(regexp = "(?i)^https?://\\S+$", message = "deve comecar com http:// ou https://") String urlDownload,
            @NotNull TipoLicenca tipoLicenca,
            @Size(max = 500) String objetivo,
            @NotEmpty List<@NotBlank @Size(max = 120) String> especiesAtividades) {
    }
}