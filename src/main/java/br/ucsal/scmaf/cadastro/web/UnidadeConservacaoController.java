package br.ucsal.scmaf.cadastro.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ucsal.scmaf.acesso.domain.Contato;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.domain.UnidadeConservacao;
import br.ucsal.scmaf.cadastro.dto.ContatoDTO;
import br.ucsal.scmaf.cadastro.dto.ResponsavelDTO;
import br.ucsal.scmaf.cadastro.dto.UnidadeConservacaoRequest;
import br.ucsal.scmaf.cadastro.dto.UnidadeConservacaoResponse;
import br.ucsal.scmaf.cadastro.service.UnidadeConservacaoService;
import br.ucsal.scmaf.core.web.BaseController;

@RestController
@RequestMapping("/api/unidades-conservacao")
public class UnidadeConservacaoController
        extends BaseController<UnidadeConservacao, UnidadeConservacaoRequest, UnidadeConservacaoResponse> {

    private final UnidadeConservacaoService ucService;

    public UnidadeConservacaoController(UnidadeConservacaoService service) {
        super(service);
        this.ucService = service;
    }

    @Override
    protected UnidadeConservacao toEntity(UnidadeConservacaoRequest request) {
        return ucService.paraEntidade(request);
    }

    @Override
    protected UnidadeConservacaoResponse toResponse(UnidadeConservacao uc) {
        return new UnidadeConservacaoResponse(
                uc.getId(),
                uc.getSigla(),
                uc.getNome(),
                paraContatoDTO(uc.getContato()),
                paraResponsavelDTO(uc.getGestor()),
                uc.getOrgaoGestor().getId(),
                uc.getDataCadastro(),
                uc.getStatus());
    }

    private ContatoDTO paraContatoDTO(Contato c) {
        return c == null ? null : new ContatoDTO(c.getEmail(), c.getTelefone());
    }

    private ResponsavelDTO paraResponsavelDTO(Responsavel r) {
        return r == null ? null
                : new ResponsavelDTO(r.getNome(), r.getCargo(), r.getEmail(), r.getTelefone());
    }
}
