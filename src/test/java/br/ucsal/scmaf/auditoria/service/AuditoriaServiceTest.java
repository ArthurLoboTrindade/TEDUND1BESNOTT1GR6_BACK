package br.ucsal.scmaf.auditoria.service;

import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.domain.LogAuditoria;
import br.ucsal.scmaf.auditoria.repository.LogAuditoriaRepository;
import br.ucsal.scmaf.core.domain.Auditavel;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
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
		service = new AuditoriaService(repositorio, request, objectMapper);
	}

	@Test
	void deveRegistrarAuditoria() throws Exception {

		when(entidade.nomeEntidade()).thenReturn("TipoManejo");
		when(entidade.identificador()).thenReturn("1");
		when(entidade.estadoAtual())
				.thenReturn(Map.of("id", 1L, "nome", "Manejo de Eucalipto", "senha", "nao-deve-aparecer"));

		when(request.getRemoteAddr()).thenReturn("192.168.0.10");

		Map<String, Object> anterior = Map.of("id", 1L, "nome", "Manejo Antigo", "senha", "senha-antiga");

		service.registrar(AcaoAuditoria.ALTERACAO, entidade, anterior, 10L);

		ArgumentCaptor<LogAuditoria> captor = ArgumentCaptor.forClass(LogAuditoria.class);

		verify(repositorio).save(captor.capture());

		LogAuditoria log = captor.getValue();

		assertEquals(10L, log.getUsuarioId());
		assertEquals("192.168.0.10", log.getIp());
		assertEquals(AcaoAuditoria.ALTERACAO, log.getAcao());
		assertEquals("TipoManejo", log.getEntidade());
		assertEquals("1", log.getEntidadeId());

		JsonNode valorAnterior = objectMapper.readTree(log.getValorAnterior());

		assertEquals(1L, valorAnterior.get("id").asLong());
		assertEquals("Manejo Antigo", valorAnterior.get("nome").asText());
		assertFalse(valorAnterior.has("senha"));

		JsonNode valorNovo = objectMapper.readTree(log.getValorNovo());

		assertEquals(1L, valorNovo.get("id").asLong());
		assertEquals("Manejo de Eucalipto", valorNovo.get("nome").asText());
		assertFalse(valorNovo.has("senha"));
	}

	@Test
	void deveRegistrarCriacaoSemValorAnterior() {

		when(entidade.nomeEntidade()).thenReturn("TipoManejo");
		when(entidade.identificador()).thenReturn("1");
		when(entidade.estadoAtual()).thenReturn(Map.of("id", 1L, "nome", "Manejo de Eucalipto"));

		when(request.getRemoteAddr()).thenReturn("192.168.0.10");

		service.registrar(AcaoAuditoria.CRIACAO, entidade, null, 10L);
		ArgumentCaptor<LogAuditoria> captor = ArgumentCaptor.forClass(LogAuditoria.class);

		verify(repositorio).save(captor.capture());

		LogAuditoria log = captor.getValue();

		assertEquals(10L, log.getUsuarioId());
		assertEquals("192.168.0.10", log.getIp());
		assertEquals(AcaoAuditoria.CRIACAO, log.getAcao());
		assertEquals("TipoManejo", log.getEntidade());
		assertEquals("1", log.getEntidadeId());

		assertNull(log.getValorAnterior());
	}

	@Test
	void deveRegistrarAuditoriaComValorNulo() throws Exception {

		Map<String, Object> estadoAtual = new LinkedHashMap<>();
		estadoAtual.put("id", 1L);
		estadoAtual.put("nome", "Manejo de Eucalipto");
		estadoAtual.put("descricao", null);

		when(entidade.nomeEntidade()).thenReturn("TipoManejo");
		when(entidade.identificador()).thenReturn("1");
		when(entidade.estadoAtual()).thenReturn(estadoAtual);
		when(request.getRemoteAddr()).thenReturn("192.168.0.10");

		service.registrar(AcaoAuditoria.ALTERACAO, entidade, null, 10L);
		ArgumentCaptor<LogAuditoria> captor = ArgumentCaptor.forClass(LogAuditoria.class);

		verify(repositorio).save(captor.capture());

		LogAuditoria log = captor.getValue();

		JsonNode valorNovo = objectMapper.readTree(log.getValorNovo());

		assertTrue(valorNovo.has("descricao"));
		assertTrue(valorNovo.get("descricao").isNull());
	}
}