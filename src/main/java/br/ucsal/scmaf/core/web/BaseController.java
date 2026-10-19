package br.ucsal.scmaf.core.web;

import br.ucsal.scmaf.core.domain.EntidadeBase;
import br.ucsal.scmaf.core.service.BaseService;
import br.ucsal.scmaf.core.web.dto.PageResponse;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

public abstract class BaseController<T extends EntidadeBase, REQ, RES> {

    protected final BaseService<T> service;

    protected BaseController(BaseService<T> service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<PageResponse<RES>> listar(
            @RequestParam Map<String, String> filtro,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<T> pagina = service.listar(filtro, pageable);

        return ResponseEntity.ok(
                PageResponse.de(pagina, this::toResponse)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<RES> buscarPorId(
            @PathVariable Long id) {

        T entidade = service.buscarPorId(id);

        return ResponseEntity.ok(toResponse(entidade));
    }

    @PostMapping
    public ResponseEntity<RES> criar(
            @Valid @RequestBody REQ request) {

        T entidade = toEntity(request);

        T criada = service.criar(entidade);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(criada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RES> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody REQ request) {

        T entidade = toEntity(request);

        T atualizada = service.atualizar(id, entidade);

        return ResponseEntity.ok(toResponse(atualizada));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(
            @PathVariable Long id,
            @RequestBody(required = false) InativacaoRequest request) {

        service.inativar(
                id,
                request == null ? null : request.motivo(),
                request == null ? null : request.descricao()
        );

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(
            @PathVariable Long id) {

        service.reativar(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }

    protected abstract T toEntity(REQ request);

    protected abstract RES toResponse(T entidade);

    public record InativacaoRequest(
            String motivo,
            String descricao) {
    }
}