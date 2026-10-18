package br.ucsal.scmaf.ponto.web;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ucsal.scmaf.core.web.BaseController;
import br.ucsal.scmaf.ponto.domain.Capacidade;
import br.ucsal.scmaf.ponto.domain.Coordenadas;
import br.ucsal.scmaf.ponto.domain.DadosSoftware;
import br.ucsal.scmaf.ponto.domain.Equipamento;
import br.ucsal.scmaf.ponto.domain.PontoMonitoramento;
import br.ucsal.scmaf.ponto.domain.SoftwareMonitoramento;
import br.ucsal.scmaf.ponto.dto.PontoRequest;
import br.ucsal.scmaf.ponto.dto.PontoResponse;
import br.ucsal.scmaf.ponto.service.PontoService;

/** /api/pontos: leitura para COLABORADOR e USUARIO, escrita so COLABORADOR (SecurityConfig). */
@RestController
@RequestMapping("/api/pontos")
public class PontoController extends BaseController<PontoMonitoramento, PontoRequest, PontoResponse> {

    public PontoController(PontoService service) {
        super(service);
    }

    @Override
    protected PontoMonitoramento toEntity(PontoRequest r) {
        List<Equipamento> equipamentos = r.equipamentos() == null ? List.of()
                : r.equipamentos().stream().map(e -> new Equipamento(e.tipo(), e.descricao())).toList();
        List<SoftwareMonitoramento> softwares = r.softwares() == null ? List.of()
                : r.softwares().stream()
                        .map(s -> new SoftwareMonitoramento(
                                new DadosSoftware(s.nome(), s.urlDownload(), s.tipoLicenca(), s.objetivo()),
                                s.especiesAtividades()))
                        .toList();
        return new PontoMonitoramento(r.sigla(), r.nome(), r.tipo(), r.descricao(),
                new Capacidade(r.capacidade().valor(), r.capacidade().unidade()),
                new Coordenadas(r.coordenadas().latitude(), r.coordenadas().longitude()),
                equipamentos, softwares);
    }

    @Override
    protected PontoResponse toResponse(PontoMonitoramento entidade) {
        return PontoResponse.de(entidade);
    }
}