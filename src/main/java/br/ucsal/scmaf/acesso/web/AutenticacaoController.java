package br.ucsal.scmaf.acesso.web;

import br.ucsal.scmaf.acesso.dto.LoginRequest;
import br.ucsal.scmaf.acesso.dto.TrocaSenhaRequest;
import br.ucsal.scmaf.acesso.dto.UsuarioLogadoResponse;
import br.ucsal.scmaf.acesso.service.TrocaSenhaService;
import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.core.web.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {

    private static final Logger log = LoggerFactory.getLogger(AutenticacaoController.class);

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final TrocaSenhaService trocaSenha;
    private final SecurityContextHolderStrategy contexto = SecurityContextHolder.getContextHolderStrategy();

    public AutenticacaoController(AuthenticationManager authenticationManager,
                                  SecurityContextRepository securityContextRepository, TrocaSenhaService trocaSenha) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.trocaSenha = trocaSenha;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        token.getToken();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest dados,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        Authentication autenticacao;
        try {
            autenticacao = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(dados.login().trim(), dados.senha()));
        } catch (AuthenticationException e) {

            log.warn("Falha de login para '{}' a partir de {}", dados.login(), request.getRemoteAddr());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ErroResponse.de(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Nao autenticado",
                    "Login ou senha invalidos.",
                    request.getRequestURI()));
        }

        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        SecurityContext novoContexto = contexto.createEmptyContext();
        novoContexto.setAuthentication(autenticacao);
        contexto.setContext(novoContexto);
        securityContextRepository.saveContext(novoContexto, request, response);

        UsuarioAutenticado usuario = (UsuarioAutenticado) autenticacao.getPrincipal();
        log.info("Login de '{}' a partir de {}", usuario.getUsername(), request.getRemoteAddr());
        return ResponseEntity.ok(UsuarioLogadoResponse.de(usuario));
    }

    @GetMapping("/me")
    public UsuarioLogadoResponse me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioLogadoResponse.de(usuario);
    }

    @PutMapping("/senha")
    public ResponseEntity<Void> trocarSenha(@AuthenticationPrincipal UsuarioAutenticado usuario,
                                            @Valid @RequestBody TrocaSenhaRequest dados) {
        trocaSenha.trocar(usuario.getId(), dados.senhaAtual(), dados.novaSenha());
        log.info("Senha alterada por '{}'", usuario.getUsername());
        return ResponseEntity.noContent().build();
    }
}