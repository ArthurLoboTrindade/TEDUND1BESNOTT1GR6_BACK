package br.ucsal.scmaf.auditoria.service;

import br.ucsal.scmaf.auditoria.dto.FiltroAuditoria;
import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.repository.LogAuditoriaRepository;
import br.ucsal.scmaf.core.domain.Auditavel;

import java.util.Map;
import java.util.LinkedHashMap;
import br.ucsal.scmaf.auditoria.domain.LogAuditoria;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import br.ucsal.scmaf.core.exception.RegraNegocioException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@Transactional
public class AuditoriaService {

	private final LogAuditoriaRepository repositorio;
	private final HttpServletRequest request;
	private final ObjectMapper objectMapper;

	public AuditoriaService(LogAuditoriaRepository repositorio, HttpServletRequest request, ObjectMapper objectMapper) {

		this.repositorio = repositorio;
		this.request = request;
		this.objectMapper = objectMapper;
	}

	public void registrar(
	        AcaoAuditoria acao,
	        Auditavel entidade,
	        Map<String, Object> anterior,
	        Long usuarioId) {

	    String ip = request.getRemoteAddr();
	    LocalDateTime dataHora = LocalDateTime.now();

	    String nomeEntidade = entidade.nomeEntidade();
	    String identificador = entidade.identificador();
	    Map<String, Object> estadoAtual =
	            acao == AcaoAuditoria.EXCLUSAO
	                    ? Map.of()
	                    : entidade.estadoAtual();

	    Map<String, Object> anteriorSeguro =
	            removerDadosSensiveis(anterior);

	    Map<String, Object> estadoAtualSeguro =
	            removerDadosSensiveis(estadoAtual);

	    String valorAnterior = paraJson(anteriorSeguro);
	    String valorNovo = paraJson(estadoAtualSeguro);

	    LogAuditoria log = new LogAuditoria(
	            dataHora,
	            usuarioId,
	            ip,
	            acao,
	            nomeEntidade,
	            identificador,
	            valorAnterior,
	            valorNovo
	    );

	    repositorio.save(log);
	}
	
	private Map<String, Object> removerDadosSensiveis(Map<String, Object> dados) {

		if (dados == null) {
			return null;
		}

		Map<String, Object> resultado = new LinkedHashMap<>(dados);

		resultado.keySet().removeIf(chave -> chave.toLowerCase().contains("senha"));

		return resultado;
	}

	private String paraJson(Map<String, Object> dados) {

		if (dados == null) {
			return null;
		}

		try {
			return objectMapper.writeValueAsString(dados);
		} catch (JacksonException e) {
			throw new IllegalStateException("Não foi possível serializar os dados da auditoria", e);
		}
	}

	public void registrarLogin(boolean sucesso, String login, Long usuarioId) {

		AcaoAuditoria acao = sucesso ? AcaoAuditoria.LOGIN : AcaoAuditoria.LOGIN_FALHA;

		String valorNovo = paraJson(Map.of("login", login));

		LogAuditoria log = new LogAuditoria(LocalDateTime.now(), usuarioId, request.getRemoteAddr(), acao, null, null,
				null, valorNovo);

		repositorio.save(log);
	}

	public void registrarLogout(Long usuarioId) {

		LogAuditoria log = new LogAuditoria(LocalDateTime.now(), usuarioId, request.getRemoteAddr(),
				AcaoAuditoria.LOGOUT, null, null, null, null);

		repositorio.save(log);
	}

	public Page<LogAuditoria> consultar(FiltroAuditoria filtro, Pageable pageable) {

		if (filtro.inicio() != null && filtro.fim() != null && filtro.inicio().isAfter(filtro.fim())) {

			throw new RegraNegocioException("A data de início não pode ser posterior à data de fim");
		}

		return repositorio.buscarPorFiltro(filtro, pageable);
	}
}
