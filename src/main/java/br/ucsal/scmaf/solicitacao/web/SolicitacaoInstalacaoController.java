package br.ucsal.scmaf.solicitacao.web;

import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoInstalacaoResponseDTO;
import br.ucsal.scmaf.solicitacao.service.SolicitacaoInstalacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes-instalacao")
@PreAuthorize("hasRole('USUARIO')")
public class SolicitacaoInstalacaoController {

    private final SolicitacaoInstalacaoService servico;

    public SolicitacaoInstalacaoController(SolicitacaoInstalacaoService servico) {
        this.servico = servico;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoInstalacaoResponseDTO> criar(@Valid @RequestBody SolicitacaoInstalacaoRequestDTO dto,
                                                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servico.criar(dto, usuario.getId()));
    }

    @GetMapping
    public List<SolicitacaoInstalacaoResponseDTO> listarDoUsuario(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servico.listarDoUsuario(usuario.getId());
    }

    @PutMapping("/{id}")
    public SolicitacaoInstalacaoResponseDTO editar(@PathVariable Long id,
                                                   @Valid @RequestBody SolicitacaoInstalacaoRequestDTO dto,
                                                   @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servico.editar(id, dto, usuario.getId());
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.cancelar(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
