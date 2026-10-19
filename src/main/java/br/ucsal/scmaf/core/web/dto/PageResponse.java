package br.ucsal.scmaf.core.web.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PageResponse<RES>(
        List<RES> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas) {

    public static <T, RES> PageResponse<RES> de(
            Page<T> page,
            Function<T, RES> conversor) {

        List<RES> conteudo = page.getContent()
                .stream()
                .map(conversor)
                .toList();

        return new PageResponse<>(
                conteudo,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}