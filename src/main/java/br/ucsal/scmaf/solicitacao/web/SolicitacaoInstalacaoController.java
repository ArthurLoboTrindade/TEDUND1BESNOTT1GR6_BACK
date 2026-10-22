package br.ucsal.scmaf.solicitacao.web;

import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.solicitacao.dto.ConclusaoInstalacaoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.ReprovacaoRequestDTO;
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

/**
 * USUARIO: pedir, ver, editar e cancelar (RF52-RF54, @PreAuthorize da classe).
 * COLABORADOR: fila, aprovar, reprovar e concluir (RF42-RF45, @PreAuthorize no metodo, que sobrepoe o da classe).
 */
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

    /** RF42 */
    @PreAuthorize("hasRole('COLABORADOR')")
    @GetMapping("/pendentes")
    public List<SolicitacaoInstalacaoResponseDTO> pendentes(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servico.listarPendentes(usuario.getId());
    }

    /** RF44 (fila das aprovadas, aguardando instalacao) */
    @PreAuthorize("hasRole('COLABORADOR')")
    @GetMapping("/aprovadas")
    public List<SolicitacaoInstalacaoResponseDTO> aprovadas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servico.listarAprovadas(usuario.getId());
    }

    /** RF43 */
    @PreAuthorize("hasRole('COLABORADOR')")
    @PatchMapping("/{id}/aprovar")
    public ResponseEntity<Void> aprovar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.aprovar(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }

    /** RF45 + RN14 */
    @PreAuthorize("hasRole('COLABORADOR')")
    @PatchMapping("/{id}/reprovar")
    public ResponseEntity<Void> reprovar(@PathVariable Long id,
                                         @RequestBody(required = false) ReprovacaoRequestDTO corpo,
                                         @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.reprovar(id, corpo == null ? null : corpo.justificativa(), usuario.getId());
        return ResponseEntity.noContent().build();
    }

    /** RF44: sem software, o corpo pode ser omitido */
    @PreAuthorize("hasRole('COLABORADOR')")
    @PatchMapping("/{id}/concluir")
    public ResponseEntity<Void> concluir(@PathVariable Long id,
                                         @RequestBody(required = false) ConclusaoInstalacaoRequestDTO corpo,
                                         @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.concluir(id, corpo == null ? null : corpo.especiesPorSoftware(), usuario.getId());
        return ResponseEntity.noContent().build();
    }
}