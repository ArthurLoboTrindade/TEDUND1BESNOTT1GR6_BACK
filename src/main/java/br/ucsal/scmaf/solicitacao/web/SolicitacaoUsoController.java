package br.ucsal.scmaf.solicitacao.web;

import java.util.List;

import br.ucsal.scmaf.solicitacao.dto.ReprovacaoRequestDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoUsoRequestDTO;
import br.ucsal.scmaf.solicitacao.dto.SolicitacaoUsoResponseDTO;
import br.ucsal.scmaf.solicitacao.service.SolicitacaoUsoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/solicitacoes-uso")
public class SolicitacaoUsoController {

    private final SolicitacaoUsoService servico;

    public SolicitacaoUsoController(SolicitacaoUsoService servico) {
        this.servico = servico;
    }

    /** RF47 */
    @PostMapping
    public ResponseEntity<SolicitacaoUsoResponseDTO> criar(@Valid @RequestBody SolicitacaoUsoRequestDTO dto,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servico.criar(dto, usuario.getId()));
    }

    /** RF50 */
    @GetMapping
    public List<SolicitacaoUsoResponseDTO> listarDoUsuario(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servico.listarDoUsuario(usuario.getId());
    }

    /** RF48 / RN19 */
    @PutMapping("/{id}")
    public SolicitacaoUsoResponseDTO editar(@PathVariable Long id, @Valid @RequestBody SolicitacaoUsoRequestDTO dto,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servico.editar(id, dto, usuario.getId());
    }

    /** RF49 / QA-14 */
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.cancelar(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('COLABORADOR')")
    @GetMapping("/pendentes")
    public List<SolicitacaoUsoResponseDTO> pendentes(@AuthenticationPrincipal  UsuarioAutenticado usuario) {
        return servico.listarPendentes(usuario.getId());
    }

    /** RF40 */
    @PreAuthorize("hasRole('COLABORADOR')")
    @PatchMapping("/{id}/aprovar")
    public ResponseEntity<Void> aprovar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.aprovar(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }

    /** RF41 / RN14 */
    @PreAuthorize("hasRole('COLABORADOR')")
    @PatchMapping("/{id}/reprovar")
    public ResponseEntity<Void> reprovar(@PathVariable Long id,
                                         @RequestBody(required = false) ReprovacaoRequestDTO corpo,
                                         @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.reprovar(id, corpo == null ? null : corpo.justificativa(), usuario.getId());
        return ResponseEntity.noContent().build();
    }

    /** RF51 */
    @PreAuthorize("hasRole('USUARIO')")
    @PatchMapping("/{id}/confirmar-liberacao")
    public ResponseEntity<Void> confirmarLiberacao(@PathVariable Long id,
                                                   @AuthenticationPrincipal UsuarioAutenticado usuario) {
        servico.confirmarLiberacao(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}