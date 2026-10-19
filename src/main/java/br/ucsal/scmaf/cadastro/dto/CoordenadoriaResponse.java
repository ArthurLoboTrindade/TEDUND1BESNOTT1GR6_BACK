package br.ucsal.scmaf.cadastro.dto;

public record CoordenadoriaResponse(
        Long id,
        Long oagId,
        String nome,
        ResponsavelDTO nomeado) {
}