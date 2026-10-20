package br.ucsal.scmaf.solicitacao.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ucsal.scmaf.acesso.domain.Usuario;
import br.ucsal.scmaf.solicitacao.domain.SolicitacaoUso;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoUsoRequestDTO;
import br.ucsal.scmaf.solicitacao.service.SolicitacaoUsoService;
import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/solicitacoes-uso")
public class SolicitacaoUsoController {
    private final SolicitacaoUsoService solicitacaoUsoService;

    public SolicitacaoUsoController(SolicitacaoUsoService solicitacaoUsoService) {
        this.solicitacaoUsoService = solicitacaoUsoService;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoUso> criar(
            @Valid @RequestBody SolicitacaoUsoRequestDTO dto,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        
        SolicitacaoUso nova = solicitacaoUsoService.criar(
                dto.pontoId(),
                usuarioLogado,
                dto.dataUso(),
                dto.horaInicio(),
                dto.horaFim()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(nova);
    }

    // RF50: GET -> Lista as solicitações do usuário logado
    @GetMapping
    public ResponseEntity<List<SolicitacaoUso>> listarDoUsuario(
            @AuthenticationPrincipal Usuario usuarioLogado) {
        
        List<SolicitacaoUso> solicitacoes = solicitacaoUsoService.listarPorUsuario(usuarioLogado);
        return ResponseEntity.ok(solicitacoes);
    }

    // RF49: PATCH /{id}/cancelar -> Inativa (cancela) a solicitação (QA-14)
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        
        solicitacaoUsoService.cancelar(id, usuarioLogado);
        return ResponseEntity.noContent().build();
            }
}
