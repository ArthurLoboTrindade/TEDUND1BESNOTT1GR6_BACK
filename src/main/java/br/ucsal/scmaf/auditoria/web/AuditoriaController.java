package br.ucsal.scmaf.auditoria.web;

import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.domain.LogAuditoria;
import br.ucsal.scmaf.auditoria.dto.FiltroAuditoria;
import br.ucsal.scmaf.auditoria.dto.LogAuditoriaResponse;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import br.ucsal.scmaf.core.web.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {

    private final AuditoriaService service;

    public AuditoriaController(AuditoriaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<PageResponse<LogAuditoriaResponse>> consultar(
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String entidade,
            @RequestParam(required = false) AcaoAuditoria acao,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        FiltroAuditoria filtro = new FiltroAuditoria(
                inicio,
                fim,
                usuarioId,
                entidade,
                acao
        );

        Pageable pageable = PageRequest.of(page, size);

        Page<LogAuditoria> resultado =
                service.consultar(filtro, pageable);

        return ResponseEntity.ok(
                PageResponse.de(
                        resultado,
                        LogAuditoriaResponse::de
                )
        );
    }
}