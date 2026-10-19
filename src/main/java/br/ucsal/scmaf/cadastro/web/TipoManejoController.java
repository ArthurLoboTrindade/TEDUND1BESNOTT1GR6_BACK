package br.ucsal.scmaf.cadastro.web;

import br.ucsal.scmaf.cadastro.domain.TipoManejo;
import br.ucsal.scmaf.cadastro.dto.TipoManejoRequest;
import br.ucsal.scmaf.cadastro.dto.TipoManejoResponse;
import br.ucsal.scmaf.cadastro.service.TipoManejoService;
import br.ucsal.scmaf.core.web.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tipos-manejo")
public class TipoManejoController
        extends BaseController<TipoManejo, TipoManejoRequest, TipoManejoResponse> {

    public TipoManejoController(TipoManejoService service) {
        super(service);
    }

    @Override
    protected TipoManejo toEntity(TipoManejoRequest request) {
        return new TipoManejo(request.nome(), request.descricao());
    }

    @Override
    protected TipoManejoResponse toResponse(TipoManejo entidade) {
        return TipoManejoResponse.de(entidade);
    }
}
