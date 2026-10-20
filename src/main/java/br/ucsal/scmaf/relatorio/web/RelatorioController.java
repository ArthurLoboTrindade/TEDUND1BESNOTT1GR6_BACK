package br.ucsal.scmaf.relatorio.web;

import br.ucsal.scmaf.ponto.dto.PontoResponse;
import br.ucsal.scmaf.relatorio.service.RelatorioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService relatorios;

    public RelatorioController(RelatorioService relatorios) {
        this.relatorios = relatorios;
    }

    /** RF46 (parte dos pontos). */
    @GetMapping("/colaborador/pontos")
    public List<PontoResponse> pontosDoColaborador() {
        return relatorios.pontosDoColaborador();
    }
}