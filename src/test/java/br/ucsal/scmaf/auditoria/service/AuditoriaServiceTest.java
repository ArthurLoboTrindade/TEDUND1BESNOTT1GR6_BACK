package br.ucsal.scmaf.auditoria.service;

import br.ucsal.scmaf.acesso.repository.CredencialUsuario;
import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.domain.LogAuditoria;
import br.ucsal.scmaf.auditoria.repository.LogAuditoriaRepository;
import br.ucsal.scmaf.core.domain.Auditavel;import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceTest {

    @Mock
    private LogAuditoriaRepository repositorio;

    @Mock
    private HttpServletRequest request;

    @Mock
    private Auditavel entidade;

    private AuditoriaService service;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void configurar() {
        service = new AuditoriaService(
                repositorio,
                request,
                objectMapper
        );
    }

    @AfterEach
    void limparSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveRegistrarAuditoria() throws Exception {

        when(entidade.nomeEntidade()).thenReturn("TipoManejo");
        when(entidade.identificador()).thenReturn("1");
        when(entidade.estadoAtual()).thenReturn(
                Map.of(
                        "id", 1L,
                        "nome", "Manejo de Eucalipto",
                        "senha", "nao-deve-aparecer"
                )
        );

        when(request.getRemoteAddr()).thenReturn("192.168.0.10");

        configurarUsuarioAutenticado();

        Map<String, Object> anterior = Map.of(
                "id", 1L,
                "nome", "Manejo Antigo",
                "senha", "senha-antiga"
        );

        service.registrar(
                AcaoAuditoria.ALTERACAO,
                entidade,
                anterior
        );

        ArgumentCaptor<LogAuditoria> captor =
                ArgumentCaptor.forClass(LogAuditoria.class);

        verify(repositorio).save(captor.capture());

        LogAuditoria log = captor.getValue();

        assertEquals(10L, log.getUsuarioId());
        assertEquals("192.168.0.10", log.getIp());
        assertEquals(AcaoAuditoria.ALTERACAO, log.getAcao());
        assertEquals("TipoManejo", log.getEntidade());
        assertEquals("1", log.getEntidadeId());

        JsonNode valorAnterior =
                objectMapper.readTree(log.getValorAnterior());

        assertEquals(1L, valorAnterior.get("id").asLong());
        assertEquals(
                "Manejo Antigo",
                valorAnterior.get("nome").asText()
        );
        assertFalse(valorAnterior.has("senha"));

        JsonNode valorNovo =
                objectMapper.readTree(log.getValorNovo());

        assertEquals(1L, valorNovo.get("id").asLong());
        assertEquals(
                "Manejo de Eucalipto",
                valorNovo.get("nome").asText()
        );
        assertFalse(valorNovo.has("senha"));
    }

    @Test
    void deveRegistrarCriacaoSemValorAnterior() {

        when(entidade.nomeEntidade()).thenReturn("TipoManejo");
        when(entidade.identificador()).thenReturn("1");
        when(entidade.estadoAtual()).thenReturn(
                Map.of(
                        "id", 1L,
                        "nome", "Manejo de Eucalipto"
                )
        );

        when(request.getRemoteAddr()).thenReturn("192.168.0.10");

        configurarUsuarioAutenticado();

        service.registrar(
                AcaoAuditoria.CRIACAO,
                entidade,
                null
        );

        ArgumentCaptor<LogAuditoria> captor =
                ArgumentCaptor.forClass(LogAuditoria.class);

        verify(repositorio).save(captor.capture());

        LogAuditoria log = captor.getValue();

        assertEquals(10L, log.getUsuarioId());
        assertEquals("192.168.0.10", log.getIp());
        assertEquals(AcaoAuditoria.CRIACAO, log.getAcao());
        assertEquals("TipoManejo", log.getEntidade());
        assertEquals("1", log.getEntidadeId());

        assertNull(log.getValorAnterior());
    }

    private void configurarUsuarioAutenticado() {

        CredencialUsuario credencial = new CredencialUsuario(
                10L,
                "admin",
                "hash-da-senha",
                "Administrador",
                true,
                Set.of("ADMIN")
        );

        UsuarioAutenticado usuario =
                UsuarioAutenticado.de(credencial);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        usuario,
                        null,
                        usuario.getAuthorities()
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
    }
}