package br.ucsal.scmaf.cadastro.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.ucsal.scmaf.acesso.domain.Contato;
import br.ucsal.scmaf.cadastro.domain.Coordenadoria;
import br.ucsal.scmaf.cadastro.domain.OrgaoAmbientalGestor;
import br.ucsal.scmaf.cadastro.domain.Responsavel;
import br.ucsal.scmaf.cadastro.dto.ContatoDTO;
import br.ucsal.scmaf.cadastro.dto.CoordenadoriaRequest;
import br.ucsal.scmaf.cadastro.dto.CoordenadoriaResponse;
import br.ucsal.scmaf.cadastro.dto.OrgaoGestorRequest;
import br.ucsal.scmaf.cadastro.dto.OrgaoGestorResponse;
import br.ucsal.scmaf.cadastro.dto.ResponsavelDTO;
import br.ucsal.scmaf.cadastro.service.OrgaoGestorService;
import br.ucsal.scmaf.core.web.BaseController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orgaos-gestores")
public class OrgaoGestorController
        extends BaseController<OrgaoAmbientalGestor, OrgaoGestorRequest, OrgaoGestorResponse> {

    private final OrgaoGestorService orgaoService;

    public OrgaoGestorController(OrgaoGestorService service) {
        super(service);
        this.orgaoService = service;
    }

    @Override
    protected OrgaoAmbientalGestor toEntity(OrgaoGestorRequest request) {
        return orgaoService.paraEntidade(request);
    }

    @Override
    protected OrgaoGestorResponse toResponse(OrgaoAmbientalGestor oag) {
        return new OrgaoGestorResponse(
                oag.getId(),
                oag.getSigla(),
                oag.getNome(),
                paraContatoDTO(oag.getContato()),
                paraResponsavelDTO(oag.getDiretorGeral()),
                oag.getDataCadastro(),
                oag.getStatus());
    }

    @GetMapping("/{id}/coordenadorias")
    public List<CoordenadoriaResponse> listarCoordenadorias(@PathVariable Long id) {
        return orgaoService.listarCoordenadorias(id).stream()
                .map(this::paraCoordenadoriaResponse)
                .toList();
    }

    @PostMapping("/{id}/coordenadorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CoordenadoriaResponse adicionarCoordenadoria(@PathVariable Long id,
            @Valid @RequestBody CoordenadoriaRequest req) {
        return paraCoordenadoriaResponse(orgaoService.adicionarCoordenadoria(
                id, req.nome(), orgaoService.paraResponsavel(req.nomeado())));
    }

    @PutMapping("/{id}/coordenadorias/{coordId}")
    public CoordenadoriaResponse alterarCoordenadoria(@PathVariable Long id,
            @PathVariable Long coordId, @Valid @RequestBody CoordenadoriaRequest req) {
        return paraCoordenadoriaResponse(orgaoService.alterarCoordenadoria(
                id, coordId, req.nome(), orgaoService.paraResponsavel(req.nomeado())));
    }

    @DeleteMapping("/{id}/coordenadorias/{coordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerCoordenadoria(@PathVariable Long id, @PathVariable Long coordId) {
        orgaoService.removerCoordenadoria(id, coordId);
    }

    private CoordenadoriaResponse paraCoordenadoriaResponse(Coordenadoria c) {
        return new CoordenadoriaResponse(
                c.getId(), c.getOag().getId(), c.getNome(), paraResponsavelDTO(c.getNomeado()));
    }

    private ContatoDTO paraContatoDTO(Contato c) {
        return c == null ? null : new ContatoDTO(c.getEmail(), c.getTelefone());
    }

    private ResponsavelDTO paraResponsavelDTO(Responsavel r) {
        return r == null ? null
                : new ResponsavelDTO(r.getNome(), r.getCargo(), r.getEmail(), r.getTelefone());
    }
}
