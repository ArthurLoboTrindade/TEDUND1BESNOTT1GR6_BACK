package br.ucsal.scmaf.auditoria.service;

import br.ucsal.scmaf.auditoria.dto.FiltroAuditoria;
import br.ucsal.scmaf.auditoria.domain.AcaoAuditoria;
import br.ucsal.scmaf.auditoria.repository.LogAuditoriaRepository;
import br.ucsal.scmaf.core.domain.Auditavel;
import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.Map;
import br.ucsal.scmaf.auditoria.domain.LogAuditoria;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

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

	public void registrar(AcaoAuditoria acao, Auditavel entidade, Map<String, Object> anterior) {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		UsuarioAutenticado usuario = null;

		if (authentication != null && authentication.getPrincipal() instanceof UsuarioAutenticado usuarioAutenticado) {

			usuario = usuarioAutenticado;
		}

		String ip = request.getRemoteAddr();

		LocalDateTime dataHora = LocalDateTime.now();

		String nomeEntidade = entidade.nomeEntidade();
		String identificador = entidade.identificador();
		Map<String, Object> estadoAtual = entidade.estadoAtual();

		Map<String, Object> anteriorSeguro = removerDadosSensiveis(anterior);

		Map<String, Object> estadoAtualSeguro = removerDadosSensiveis(estadoAtual);

		String valorAnterior = paraJson(anteriorSeguro);

		String valorNovo = paraJson(estadoAtualSeguro);

		LogAuditoria log = new LogAuditoria(dataHora, usuario != null ? usuario.getId() : null, ip, acao, nomeEntidade,
				identificador, valorAnterior, valorNovo);

		repositorio.save(log);

	}

	private Map<String, Object> removerDadosSensiveis(Map<String, Object> dados) {

		if (dados == null) {
			return null;
		}

		return dados.entrySet().stream().filter(entry -> !entry.getKey().toLowerCase().contains("senha"))
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
	}

	private String paraJson(Map<String, Object> dados) {

		if (dados == null) {
			return null;
		}

		try {
		    return objectMapper.writeValueAsString(dados);
		} catch (JacksonException e) {
		    throw new IllegalStateException(
		            "Não foi possível serializar os dados da auditoria", e);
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
	
	public Page<LogAuditoria> consultar(
	        FiltroAuditoria filtro,
	        Pageable pageable) {

	    if (filtro.inicio() != null
	            && filtro.fim() != null
	            && filtro.inicio().isAfter(filtro.fim())) {

	    	throw new RegraNegocioException(
	    	        "A data de início não pode ser posterior à data de fim"
	    	);
	    }

	    return repositorio.buscarPorFiltro(filtro, pageable);
	}
}
