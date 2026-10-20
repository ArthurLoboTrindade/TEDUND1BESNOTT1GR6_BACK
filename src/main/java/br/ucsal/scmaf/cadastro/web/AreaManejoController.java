
package br.ucsal.scmaf.cadastro.web;

import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ucsal.scmaf.cadastro.domain.AreaManejo;
import br.ucsal.scmaf.cadastro.dto.AreaManejoRequest;
import br.ucsal.scmaf.cadastro.dto.AreaManejoResponse;
import br.ucsal.scmaf.cadastro.service.AreaManejoService;
import br.ucsal.scmaf.core.web.BaseController;

@RestController
@RequestMapping("/api/areas-manejo")
public class AreaManejoController extends
        BaseController<AreaManejo, AreaManejoRequest, AreaManejoResponse> {

    private final AreaManejoService areaManejoService;

    public AreaManejoController(AreaManejoService service) {
        super(service);
        this.areaManejoService = service;
    }

    @Override
    protected AreaManejo toEntity(AreaManejoRequest request) {
        return areaManejoService.converterRequest(request);
    }

    @Override
    protected AreaManejoResponse toResponse(AreaManejo entidade) {
        return new AreaManejoResponse(
                entidade.getId(),
                entidade.getSigla(),
                entidade.getDescricao(),
                new AreaManejoResponse.ResponsavelResponse(
                        entidade.getResponsavelTecnico().getNome(),
                        entidade.getResponsavelTecnico().getCargo(),
                        entidade.getResponsavelTecnico().getEmail(),
                        entidade.getResponsavelTecnico().getTelefone()),
                entidade.getUnidadeConservacao().getId(),
                entidade.getTiposManejo().stream()
                        .map(tipo -> tipo.getId())
                        .collect(Collectors.toSet()),
                entidade.getDataCadastro(),
                entidade.getStatus());
    }
}
