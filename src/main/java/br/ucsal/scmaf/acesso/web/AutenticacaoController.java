package br.ucsal.scmaf.acesso.web;

import br.ucsal.scmaf.acesso.dto.LoginRequest;
import br.ucsal.scmaf.acesso.dto.UsuarioLogadoResponse;
import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {

    private static final Logger log = LoggerFactory.getLogger(AutenticacaoController.class);

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SecurityContextHolderStrategy contexto = SecurityContextHolder.getContextHolderStrategy();
    private final AuditoriaService auditoriaService;

    public AutenticacaoController(AuthenticationManager authenticationManager,
                                  SecurityContextRepository securityContextRepository, AuditoriaService auditoriaService) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.auditoriaService = auditoriaService;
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
            auditoriaService.registrarLogin(false, dados.login().trim(), null);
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
        auditoriaService.registrarLogin(true, usuario.getUsername(), usuario.getId());
        return ResponseEntity.ok(UsuarioLogadoResponse.de(usuario));
    }

    @GetMapping("/me")
    public UsuarioLogadoResponse me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioLogadoResponse.de(usuario);
    }
}